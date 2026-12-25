package com.utkarsh.tradecurse.service;

import com.utkarsh.tradecurse.entity.UserModel;
import com.utkarsh.tradecurse.entity.Wallet;
import com.utkarsh.tradecurse.repository.WalletRepo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final WalletRepo walletRepo;

    public WalletService(WalletRepo walletRepo) {
        this.walletRepo = walletRepo;
    }

    public void createWallet(UserModel user) {
        Wallet wallet=new Wallet();
        wallet.setUser(user);
        wallet.setCashBalance(BigDecimal.valueOf(100000));
        wallet.setReservedBalance(BigDecimal.ZERO);
        walletRepo.save(wallet);
    }
}
