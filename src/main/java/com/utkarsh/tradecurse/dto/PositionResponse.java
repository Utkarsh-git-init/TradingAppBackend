package com.utkarsh.tradecurse.dto;

import java.math.BigDecimal;

public record PositionResponse(
        Integer companyId,
        String companyName,
        String symbol,
        Integer quantity,
        Integer reservedQuantity,
        Integer availableQuantity,
        BigDecimal avgBuyPrice,
        BigDecimal currentPrice,
        BigDecimal investedValue,
        BigDecimal currentValue,
        BigDecimal unrealizedProfitLoss,
        BigDecimal unrealizedProfitLossPercentage
) {}