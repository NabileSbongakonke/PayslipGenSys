package com.sicelinkosi.payslip.dto;

import com.sicelinkosi.payslip.enums.PayslipStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PayslipForm {
    private Long employeeId;
    private LocalDate paymentDate;
    private Integer payslipMonth;
    private Integer payslipYear;
    private BigDecimal grossSalary = BigDecimal.ZERO;
    private BigDecimal costToCompany = BigDecimal.ZERO;
    private BigDecimal paye = BigDecimal.ZERO;
    private BigDecimal uif = BigDecimal.ZERO;
    private BigDecimal totalEarnings = BigDecimal.ZERO;
    private BigDecimal totalDeductions = BigDecimal.ZERO;
    private BigDecimal nettPay = BigDecimal.ZERO;
    private PayslipStatus status = PayslipStatus.DRAFT;
    private boolean overridePaye;
    private boolean overrideUif;
}
