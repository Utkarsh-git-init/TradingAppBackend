package com.utkarsh.tradecurse.dto;

import com.utkarsh.tradecurse.enums.OrderSide;
import com.utkarsh.tradecurse.enums.OrderType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderDto {
    private Integer companyId;
    private OrderSide orderSide;
    private OrderType orderType;
    private Integer quantity;
    private BigDecimal limitPrice;
}
