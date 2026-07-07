package com.sicelinkosi.payslip.entity;

import com.sicelinkosi.payslip.enums.PayslipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_employee_payslip_month_year",
        columnNames = {"employee_id", "payslip_month", "payslip_year"}
))
public class Payslip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Employee employee;

    @Column(nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payslip_month", nullable = false)
    private Integer payslipMonth;

    @Column(name = "payslip_year", nullable = false)
    private Integer payslipYear;

    @Column(nullable = false)
    private Integer taxYear;

    private BigDecimal costToCompany = BigDecimal.ZERO;
    private BigDecimal grossSalary = BigDecimal.ZERO;
    private BigDecimal paye = BigDecimal.ZERO;
    private BigDecimal uif = BigDecimal.ZERO;
    private BigDecimal totalEarnings = BigDecimal.ZERO;
    private BigDecimal totalDeductions = BigDecimal.ZERO;
    private BigDecimal nettPay = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayslipStatus status = PayslipStatus.DRAFT;

    @ManyToOne
    private User createdBy;

    @ManyToOne
    private User updatedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
