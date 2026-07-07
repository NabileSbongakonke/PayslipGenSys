package com.sicelinkosi.payslip.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class TaxYearConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer taxYear;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private BigDecimal primaryRebate;
    private BigDecimal secondaryRebate;
    private BigDecimal tertiaryRebate;
    private BigDecimal under65Threshold;
    private BigDecimal age65To74Threshold;
    private BigDecimal age75AndOlderThreshold;
    private BigDecimal uifMonthlyCeiling;
    private BigDecimal uifEmployeePercentage;
    private BigDecimal uifEmployerPercentage;
    private BigDecimal uifEmployeeMaximumContribution;
    private BigDecimal uifEmployerMaximumContribution;

    @OneToMany(mappedBy = "taxYearConfig", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("lowerLimit asc")
    private List<TaxBracket> brackets = new ArrayList<>();
}
