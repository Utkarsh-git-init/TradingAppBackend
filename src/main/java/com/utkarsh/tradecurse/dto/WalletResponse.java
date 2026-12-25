package com.utkarsh.tradecurse.dto;

import java.math.BigDecimal;

public record WalletResponse(
        BigDecimal cashBalance,
        BigDecimal reservedBalance,
        BigDecimal availableBalance
) {}
