
package com.utkarsh.tradecurse.dto;

import com.utkarsh.tradecurse.enums.OrderSide;
import com.utkarsh.tradecurse.enums.OrderStatus;
import com.utkarsh.tradecurse.enums.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        Integer companyId,
        String companyName,
        String symbol,
        OrderSide orderSide,
        OrderType orderType,
        Integer quantity,
        BigDecimal limitPrice,
        BigDecimal executedPrice,
        OrderStatus orderStatus,
        LocalDateTime createdAt,
        LocalDateTime executedAt
) {}
