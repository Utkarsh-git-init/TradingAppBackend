package com.utkarsh.tradecurse.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "positions",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "company_id"})})
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private UserModel user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id",nullable = false)
    private Company company;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false,precision = 19, scale = 2)
    private BigDecimal avgBuyPrice;

    @Column(nullable = false)
    private Integer reservedQuantity;
}
