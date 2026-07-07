package com.sicelinkosi.payslip.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class TaxBracket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private TaxYearConfig taxYearConfig;

    @Column(nullable = false)
    private BigDecimal lowerLimit;

    private BigDecimal upperLimit;

    @Column(nullable = false)
    private BigDecimal baseTax;

    @Column(nullable = false)
    private BigDecimal rate;

    @Column(nullable = false)
    private BigDecimal amountAbove;
}
