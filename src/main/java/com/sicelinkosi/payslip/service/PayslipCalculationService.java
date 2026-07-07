package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.entity.TaxYearConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PayslipCalculationService {
    private final TaxYearService taxYearService;

    public Payslip calculatePayslipTotals(Payslip payslip, boolean overridePaye, boolean overrideUif) {
        TaxYearConfig config = taxYearService.findTaxYearForPaymentDate(payslip.getPaymentDate());
        payslip.setTaxYear(config.getTaxYear());
        if (!overridePaye) {
            payslip.setPaye(calculatePAYE(payslip));
        }
        if (!overrideUif) {
            payslip.setUif(calculateUIF(payslip.getGrossSalary(), config));
        }
        payslip.setTotalEarnings(money(payslip.getGrossSalary()));
        payslip.setTotalDeductions(money(payslip.getPaye()).add(money(payslip.getUif())));
        payslip.setNettPay(calculateNetPay(payslip));
        return payslip;
    }

    public BigDecimal calculatePAYE(Payslip payslip) {
        return taxYearService.calculateMonthlyPAYE(
                money(payslip.getGrossSalary()),
                payslip.getEmployee().getDateOfBirth(),
                payslip.getPaymentDate()
        );
    }

    public BigDecimal calculateUIF(BigDecimal grossSalary, TaxYearConfig config) {
        BigDecimal remuneration = money(grossSalary);
        if (remuneration.compareTo(config.getUifMonthlyCeiling()) > 0) {
            return money(config.getUifEmployeeMaximumContribution());
        }
        return money(remuneration.multiply(config.getUifEmployeePercentage()));
    }

    public BigDecimal calculateNetPay(Payslip payslip) {
        return money(payslip.getTotalEarnings()).subtract(money(payslip.getTotalDeductions())).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }
}
