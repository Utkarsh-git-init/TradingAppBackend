package com.utkarsh.tradecurse.dto;

import java.math.BigDecimal;

public record PortfolioSummaryResponse(
        BigDecimal cashBalance,
        BigDecimal reservedBalance,
        BigDecimal availableBalance,
        BigDecimal investedValue,
        BigDecimal holdingsValue,
        BigDecimal unrealizedProfitLoss,
        BigDecimal totalPortfolioValue
) {}