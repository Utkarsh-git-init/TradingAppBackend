package com.utkarsh.tradecurse.repository;

import com.utkarsh.tradecurse.entity.Company;
import com.utkarsh.tradecurse.entity.Order;
import com.utkarsh.tradecurse.entity.UserModel;
import com.utkarsh.tradecurse.enums.OrderStatus;
import com.utkarsh.tradecurse.enums.OrderType;
import org.aspectj.weaver.ast.Or;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Long> {
    List<Order> findByCompanyAndOrderType(Company company, OrderType orderType);

    List<Order> findByCompanyAndOrderTypeAndOrderStatus(Company company, OrderType orderType, OrderStatus orderStatus);

    List<Order> findAllByUserOrderByCreatedAtDesc(UserModel user);

    List<Order> findAllByUserAndOrderStatusOrderByCreatedAtDesc(UserModel user, OrderStatus orderStatus);

    Optional<Order> findByIdAndUser(Long id, UserModel user);
}
