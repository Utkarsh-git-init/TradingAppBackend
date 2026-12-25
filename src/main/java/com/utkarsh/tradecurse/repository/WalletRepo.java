package com.utkarsh.tradecurse.repository;

import com.utkarsh.tradecurse.entity.UserModel;
import com.utkarsh.tradecurse.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepo extends JpaRepository<Wallet, Long> {
    Wallet getByUser(UserModel user);
}
