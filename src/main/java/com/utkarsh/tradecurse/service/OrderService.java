package com.utkarsh.tradecurse.service;

import com.utkarsh.tradecurse.dto.OrderDto;
import com.utkarsh.tradecurse.dto.OrderResponse;
import com.utkarsh.tradecurse.entity.*;
import com.utkarsh.tradecurse.enums.OrderSide;
import com.utkarsh.tradecurse.enums.OrderStatus;
import com.utkarsh.tradecurse.enums.OrderType;
import com.utkarsh.tradecurse.model.UserPrincipal;
import com.utkarsh.tradecurse.repository.OrderRepo;
import com.utkarsh.tradecurse.repository.PositionRepo;
import com.utkarsh.tradecurse.repository.UserRepo;
import com.utkarsh.tradecurse.repository.WalletRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class OrderService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final CompanyService companyService;
    private final UserRepo userRepo;
    private final OrderRepo orderRepo;
    private final WalletRepo walletRepo;
    private final PositionRepo positionRepo;

    public OrderService(
            CompanyService companyService,
            UserRepo userRepo,
            OrderRepo orderRepo,
            WalletRepo walletRepo,
            PositionRepo positionRepo
    ) {
        this.companyService = companyService;
        this.userRepo = userRepo;
        this.orderRepo = orderRepo;
        this.walletRepo = walletRepo;
        this.positionRepo = positionRepo;
    }

    @Transactional
    public void placeOrder(OrderDto orderDto, UserPrincipal userPrincipal) {

        Company company = companyService
                .getCompanies()
                .get(orderDto.getCompanyId());
        if (company == null)
            throw new RuntimeException("Company not found");
        UserModel user = userRepo
                .findByUsername(userPrincipal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (orderDto.getQuantity() == null || orderDto.getQuantity() <= 0)
            throw new RuntimeException("Quantity must be greater than zero");
        if (orderDto.getOrderType() == null)
            throw new RuntimeException("Order type is required");
        if (orderDto.getOrderSide() == null)
            throw new RuntimeException("Order side is required");
        if (orderDto.getOrderType() == OrderType.LIMIT) {
            if (orderDto.getLimitPrice() == null ||
                    orderDto.getLimitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Invalid limit price");
            }
        }
        Order order = new Order();

        order.setCompany(company);
        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now(IST));
        order.setQuantity(orderDto.getQuantity());
        order.setOrderSide(orderDto.getOrderSide());
        order.setOrderType(orderDto.getOrderType());
        order.setOrderStatus(OrderStatus.PENDING);

        if (orderDto.getOrderType() == OrderType.LIMIT) {
            order.setLimitPrice(orderDto.getLimitPrice());
            prepareLimitOrder(order);
        } else {
            executeMarketOrder(order);
        }
        orderRepo.save(order);
    }

    private void prepareLimitOrder(Order order) {
        Wallet wallet=walletRepo.getByUser(order.getUser());
        if(wallet==null)
            throw new RuntimeException("Wallet not found");
        if(order.getOrderSide()==OrderSide.BUY)
            reserveCash(wallet,order);
        else
            reserveShares(order);
    }

    private void reserveShares(Order order) {
        Position position=positionRepo.getByUserAndCompany(order.getUser(),order.getCompany());
        if(position==null)
            throw new RuntimeException("User does not own this stock");
        int availableQuantity=position.getQuantity()-position.getReservedQuantity();
        if(availableQuantity<order.getQuantity())
            throw new RuntimeException("Not enough shares");
        position.setReservedQuantity(position.getReservedQuantity()+order.getQuantity());
        positionRepo.save(position);
    }

    private void reserveCash(Wallet wallet, Order order) {
        BigDecimal totalAmount=order.getLimitPrice()
                .multiply(BigDecimal.valueOf(order.getQuantity()));
        BigDecimal availableBalance=wallet.getCashBalance().subtract(wallet.getReservedBalance());
        if(availableBalance.compareTo(totalAmount)<0)
            throw new RuntimeException("Insufficient funds");
        wallet.setReservedBalance(wallet.getReservedBalance().add(totalAmount));
        walletRepo.save(wallet);
    }

    private void executeMarketOrder(Order order) {
        Wallet wallet = walletRepo.getByUser(order.getUser());
        if (wallet == null)
            throw new RuntimeException("Wallet not found");
        BigDecimal currentPrice = companyService
                .getCompanies()
                .get(order.getCompany().getId())
                .getCurrentPrice();
        int quantity = order.getQuantity();
        if (order.getOrderSide() == OrderSide.BUY) {
            executeMarketBuy(order, wallet, currentPrice, quantity);
        } else {
            executeMarketSell(order, wallet, currentPrice, quantity);
        }
    }

    private void executeMarketBuy(Order order, Wallet wallet, BigDecimal price, int quantity) {
        BigDecimal totalCost = price.multiply(BigDecimal.valueOf(quantity));
        BigDecimal availableCash = wallet
                .getCashBalance()
                .subtract(wallet.getReservedBalance());
        if (availableCash.compareTo(totalCost) < 0)
            throw new RuntimeException("Insufficient funds");
        // Deduct money
        wallet.setCashBalance(wallet.getCashBalance().subtract(totalCost));
        // Find existing position
        Position position = positionRepo
                .getByUserAndCompany(order.getUser(), order.getCompany());
        if (position == null) {
            position = new Position();
            position.setUser(order.getUser());
            position.setCompany(order.getCompany());
            position.setQuantity(quantity);
            position.setAvgBuyPrice(price);
            position.setReservedQuantity(0);
        } else {
            int oldQuantity = position.getQuantity();
            BigDecimal oldTotalCost =
                    position.getAvgBuyPrice()
                            .multiply(BigDecimal.valueOf(oldQuantity));
            BigDecimal newTotalCost =
                    price.multiply(BigDecimal.valueOf(quantity));
            int newQuantity = oldQuantity + quantity;
            BigDecimal newAveragePrice =
                    oldTotalCost
                            .add(newTotalCost)
                            .divide(
                                    BigDecimal.valueOf(newQuantity),
                                    2,
                                    RoundingMode.HALF_UP
                            );
            position.setQuantity(newQuantity);
            position.setAvgBuyPrice(newAveragePrice);
        }
        positionRepo.save(position);
        walletRepo.save(wallet);

        // Complete order
        order.setExecutedPrice(price);
        order.setExecutedAt(LocalDateTime.now(IST));
        order.setOrderStatus(OrderStatus.FILLED);
    }

    private void executeMarketSell(Order order, Wallet wallet, BigDecimal price, int quantity) {
        Position position = positionRepo
                .getByUserAndCompany(order.getUser(), order.getCompany());
        if (position == null)
            throw new RuntimeException("User does not own this stock");
        int availableQuantity =
                position.getQuantity()
                        - position.getReservedQuantity();
        if (availableQuantity < quantity)
            throw new RuntimeException("User does not have enough stocks");
        BigDecimal totalValue = price.multiply(BigDecimal.valueOf(quantity));
        // Remove shares
        position.setQuantity(position.getQuantity() - quantity);
        // Add money
        wallet.setCashBalance(wallet.getCashBalance().add(totalValue));
        // Complete order
        order.setExecutedPrice(price);
        order.setExecutedAt(LocalDateTime.now(IST));
        order.setOrderStatus(OrderStatus.FILLED);
        positionRepo.save(position);
        walletRepo.save(wallet);
    }

    @Transactional
    public void processLimitOrders(Company company) {
        List<Order> orders=orderRepo.findByCompanyAndOrderTypeAndOrderStatus(company,OrderType.LIMIT,OrderStatus.PENDING);
        for(Order order:orders){
            BigDecimal currPrice=company.getCurrentPrice();
            if(shouldExecute(order,currPrice))
                executeLimitOrder(order,currPrice);
        }
    }

    private boolean shouldExecute(Order order, BigDecimal currPrice) {
        if(order.getOrderSide()==OrderSide.BUY){
            return currPrice.compareTo(order.getLimitPrice())<=0;
        }
        return currPrice.compareTo(order.getLimitPrice())>=0;
    }

    @Transactional
    public void executeLimitOrder(Order order, BigDecimal currPrice) {
        Wallet wallet=walletRepo.getByUser(order.getUser());
        if(order.getOrderSide()==OrderSide.BUY){
            executeLimitBuy(order,wallet,currPrice);
        }else{
            executeLimitSell(order,wallet,currPrice);
        }
        orderRepo.save(order);
    }

    private void executeLimitBuy(Order order,Wallet wallet,BigDecimal executionPrice){
        BigDecimal reservedAmount=order.getLimitPrice()
                .multiply(BigDecimal.valueOf(order.getQuantity()));
        BigDecimal actualCost=executionPrice
                .multiply(BigDecimal.valueOf(order.getQuantity()));
        // Release reserved money
        wallet.setReservedBalance(wallet.getReservedBalance()
                .subtract(reservedAmount));
        // Pay actual execution cost
        wallet.setCashBalance(wallet.getCashBalance()
                        .subtract(actualCost));
        order.setOrderStatus(OrderStatus.FILLED);
        order.setExecutedPrice(executionPrice);
        order.setExecutedAt(LocalDateTime.now(IST));
        updatePositionAfterLimitBuy(order);
        walletRepo.save(wallet);
    }

    private void updatePositionAfterLimitBuy(Order order) {
        Position position=positionRepo.getByUserAndCompany(order.getUser(),order.getCompany());
        if(position==null){
            position=new Position();
            position.setUser(order.getUser());
            position.setCompany(order.getCompany());
            position.setQuantity(order.getQuantity());
            position.setAvgBuyPrice(order.getExecutedPrice());
            position.setReservedQuantity(0);
        }else{
            int oldQuantity = position.getQuantity();
            BigDecimal oldCost = position.getAvgBuyPrice()
                            .multiply(BigDecimal.valueOf(oldQuantity));
            BigDecimal newCost = order.getExecutedPrice()
                    .multiply(BigDecimal.valueOf(order.getQuantity()));
            int newQuantity = oldQuantity + order.getQuantity();
            BigDecimal newAverage = oldCost
                    .add(newCost)
                    .divide(BigDecimal.valueOf(newQuantity),
                                    2,
                                    RoundingMode.HALF_UP);
            position.setQuantity(newQuantity);
            position.setAvgBuyPrice(newAverage);
        }
        positionRepo.save(position);
    }

    private void executeLimitSell(Order order, Wallet wallet, BigDecimal executionPrice) {
        Position position = positionRepo.getByUserAndCompany(order.getUser(), order.getCompany());
        BigDecimal actualValue=executionPrice.
                multiply(BigDecimal.valueOf(order.getQuantity()));
        position.setReservedQuantity(position.getReservedQuantity()-order.getQuantity());
        position.setQuantity(position.getQuantity()-order.getQuantity());
        wallet.setCashBalance(wallet.getCashBalance().add(actualValue));

        positionRepo.save(position);
        walletRepo.save(wallet);

        order.setExecutedPrice(executionPrice);
        order.setExecutedAt(LocalDateTime.now(IST));
        order.setOrderStatus(OrderStatus.FILLED);
    }




    @Transactional
    public void cancelOrder(Long orderId, UserPrincipal userPrincipal) {

        UserModel user = userRepo.findByUsername(userPrincipal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Ensure the order belongs to the logged-in user
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot cancel this order");
        }

        // Only pending orders can be cancelled
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be cancelled");
        }

        if (order.getOrderSide() == OrderSide.BUY) {
            releaseReservedCash(order);
        } else {
            releaseReservedShares(order);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepo.save(order);
    }

    private void releaseReservedCash(Order order) {

        Wallet wallet = walletRepo.getByUser(order.getUser());

        BigDecimal reservedAmount = order.getLimitPrice()
                .multiply(BigDecimal.valueOf(order.getQuantity()));

        if (wallet == null ||
                wallet.getReservedBalance().compareTo(reservedAmount) < 0) {
            throw new IllegalStateException("Invalid wallet reservation");
        }

        wallet.setReservedBalance(
                wallet.getReservedBalance().subtract(reservedAmount)
        );

        walletRepo.save(wallet);
    }

    private void releaseReservedShares(Order order) {

        Position position = positionRepo.getByUserAndCompany(
                order.getUser(), order.getCompany()
        );

        if (position == null ||
                position.getReservedQuantity() < order.getQuantity()) {
            throw new IllegalStateException("Invalid share reservation");
        }

        position.setReservedQuantity(
                position.getReservedQuantity() - order.getQuantity()
        );

        positionRepo.save(position);
    }



    @Transactional(readOnly = true)
    public List<OrderResponse> getOrderHistory(
            UserPrincipal userPrincipal,
            OrderStatus status
    ) {
        UserModel user = userRepo.findByUsername(userPrincipal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders;

        if (status == null) {

            orders = orderRepo.findAllByUserOrderByCreatedAtDesc(user);
        } else {
            orders = orderRepo
                    .findAllByUserAndOrderStatusOrderByCreatedAtDesc(
                            user, status
                    );
        }

        return orders.stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(
            Long orderId,
            UserPrincipal userPrincipal
    ) {
        UserModel user = userRepo.findByUsername(userPrincipal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderRepo
                .findByIdAndUser(orderId, user)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        return toOrderResponse(order);
    }

    private OrderResponse toOrderResponse(Order order) {
        Company company = order.getCompany();

        return new OrderResponse(
                order.getId(),
                company.getId(),
                company.getName(),
                company.getSymbol(),
                order.getOrderSide(),
                order.getOrderType(),
                order.getQuantity(),
                order.getLimitPrice(),
                order.getExecutedPrice(),
                order.getOrderStatus(),
                order.getCreatedAt(),
                order.getExecutedAt()
        );
    }

}