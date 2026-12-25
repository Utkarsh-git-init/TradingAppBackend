package com.utkarsh.tradecurse.controller;

import com.utkarsh.tradecurse.dto.PortfolioSummaryResponse;
import com.utkarsh.tradecurse.dto.PositionResponse;
import com.utkarsh.tradecurse.dto.WalletResponse;
import com.utkarsh.tradecurse.model.UserPrincipal;
import com.utkarsh.tradecurse.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/portfolio")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/wallet")
    public WalletResponse getWallet(
            @AuthenticationPrincipal UserPrincipal principal) {

        return portfolioService.getWallet(principal);
    }

    @GetMapping("/positions")
    public List<PositionResponse> getPositions(
            @AuthenticationPrincipal UserPrincipal principal) {

        return portfolioService.getPositions(principal);
    }

    @GetMapping("/summary")
    public PortfolioSummaryResponse getSummary(
            @AuthenticationPrincipal UserPrincipal principal) {

        return portfolioService.getSummary(principal);
    }
}