package com.utkarsh.tradecurse.service;

import com.utkarsh.tradecurse.dto.PortfolioSummaryResponse;
import com.utkarsh.tradecurse.dto.PositionResponse;
import com.utkarsh.tradecurse.dto.WalletResponse;
import com.utkarsh.tradecurse.entity.Company;
import com.utkarsh.tradecurse.entity.Position;
import com.utkarsh.tradecurse.entity.UserModel;
import com.utkarsh.tradecurse.entity.Wallet;
import com.utkarsh.tradecurse.model.UserPrincipal;
import com.utkarsh.tradecurse.repository.PositionRepo;
import com.utkarsh.tradecurse.repository.UserRepo;
import com.utkarsh.tradecurse.repository.WalletRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioService {

    private final WalletRepo walletRepo;
    private final PositionRepo positionRepo;
    private final UserRepo userRepo;

    public WalletResponse getWallet(UserPrincipal principal) {

        UserModel user = getUser(principal);

        Wallet wallet = walletRepo.getByUser(user);

        if (wallet == null) {
            throw new RuntimeException("Wallet not found");
        }

        BigDecimal availableBalance =
                wallet.getCashBalance().subtract(wallet.getReservedBalance());

        return new WalletResponse(
                wallet.getCashBalance(),
                wallet.getReservedBalance(),
                availableBalance
        );
    }

    public List<PositionResponse> getPositions(UserPrincipal principal) {

        UserModel user = getUser(principal);

        List<Position> positions = positionRepo.findAllByUser(user);

        return positions.stream()
                .map(this::toPositionResponse)
                .toList();
    }

    private PositionResponse toPositionResponse(Position position) {

        Company company = position.getCompany(); //current value from db

        BigDecimal avgBuyPrice = position.getAvgBuyPrice();
        BigDecimal currentPrice = company.getCurrentPrice();

        BigDecimal investedValue = avgBuyPrice.multiply(
                BigDecimal.valueOf(position.getQuantity())
        );

        BigDecimal currentValue = currentPrice.multiply(
                BigDecimal.valueOf(position.getQuantity())
        );

        BigDecimal profitLoss = currentValue.subtract(investedValue);

        BigDecimal profitLossPercentage = BigDecimal.ZERO;

        if (investedValue.compareTo(BigDecimal.ZERO) > 0) {
            profitLossPercentage = profitLoss
                    .multiply(BigDecimal.valueOf(100))
                    .divide(investedValue, 2, RoundingMode.HALF_UP);
        }

        return new PositionResponse(
                company.getId(),
                company.getName(),
                company.getSymbol(),
                position.getQuantity(),
                position.getReservedQuantity(),
                position.getQuantity() - position.getReservedQuantity(),
                avgBuyPrice,
                currentPrice,
                investedValue,
                currentValue,
                profitLoss,
                profitLossPercentage
        );
    }

    public PortfolioSummaryResponse getSummary(UserPrincipal principal) {

        UserModel user = getUser(principal);

        Wallet wallet = walletRepo.getByUser(user);

        if (wallet == null) {
            throw new RuntimeException("Wallet not found");
        }

        List<Position> positions = positionRepo.findAllByUser(user);

        BigDecimal investedValue = BigDecimal.ZERO;
        BigDecimal holdingsValue = BigDecimal.ZERO;

        for (Position position : positions) {

            BigDecimal quantity = BigDecimal.valueOf(position.getQuantity());

            investedValue = investedValue.add(
                    position.getAvgBuyPrice().multiply(quantity)
            );

            holdingsValue = holdingsValue.add(
                    position.getCompany().getCurrentPrice().multiply(quantity)
            );
        }

        BigDecimal unrealizedProfitLoss =
                holdingsValue.subtract(investedValue);

        BigDecimal availableBalance =
                wallet.getCashBalance().subtract(wallet.getReservedBalance());

        BigDecimal totalPortfolioValue =
                wallet.getCashBalance().add(holdingsValue);

        return new PortfolioSummaryResponse(
                wallet.getCashBalance(),
                wallet.getReservedBalance(),
                availableBalance,
                investedValue,
                holdingsValue,
                unrealizedProfitLoss,
                totalPortfolioValue
        );
    }

    private UserModel getUser(UserPrincipal principal) {

        return userRepo.findByUsername(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}