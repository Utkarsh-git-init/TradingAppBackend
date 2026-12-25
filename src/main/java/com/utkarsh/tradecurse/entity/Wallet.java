package com.utkarsh.tradecurse.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", unique = true,nullable = false)
    private UserModel user;

    @Column(nullable = false, precision = 19,scale = 2)
    private BigDecimal cashBalance;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal reservedBalance;
}
