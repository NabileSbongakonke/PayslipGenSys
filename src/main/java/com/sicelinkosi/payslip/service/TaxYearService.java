package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.TaxBracket;
import com.sicelinkosi.payslip.entity.TaxYearConfig;
import com.sicelinkosi.payslip.repository.TaxYearConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaxYearService {
    private final TaxYearConfigRepository taxYearConfigRepository;

    public TaxYearConfig findTaxYearForPaymentDate(LocalDate paymentDate) {
        return taxYearConfigRepository
                .findByStartDateLessThanEqualAndEndDateGreaterThanEqual(paymentDate, paymentDate)
                .orElseThrow(() -> new IllegalStateException("No tax year config for payment date " + paymentDate));
    }

    public List<TaxBracket> getTaxBracketsForTaxYear(Integer taxYear) {
        return taxYearConfigRepository.findByTaxYear(taxYear)
                .orElseThrow(() -> new IllegalStateException("No tax year config for " + taxYear))
                .getBrackets();
    }

    public BigDecimal calculateAnnualTax(BigDecimal annualTaxableIncome, Integer taxYear) {
        TaxBracket bracket = getTaxBracketsForTaxYear(taxYear).stream()
                .filter(row -> annualTaxableIncome.compareTo(row.getLowerLimit()) >= 0)
                .filter(row -> row.getUpperLimit() == null || annualTaxableIncome.compareTo(row.getUpperLimit()) <= 0)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No bracket found for annual income " + annualTaxableIncome));

        return bracket.getBaseTax()
                .add(annualTaxableIncome.subtract(bracket.getAmountAbove()).multiply(bracket.getRate()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateMonthlyPAYE(BigDecimal monthlyGrossSalary, LocalDate dateOfBirth, LocalDate paymentDate) {
        TaxYearConfig config = findTaxYearForPaymentDate(paymentDate);
        BigDecimal annualIncome = monthlyGrossSalary.multiply(BigDecimal.valueOf(12));
        BigDecimal annualTax = calculateAnnualTax(annualIncome, config.getTaxYear());
        BigDecimal rebate = rebateFor(config, dateOfBirth, paymentDate);
        BigDecimal afterRebate = annualTax.subtract(rebate).max(BigDecimal.ZERO);
        return afterRebate.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal rebateFor(TaxYearConfig config, LocalDate dateOfBirth, LocalDate paymentDate) {
        BigDecimal rebate = config.getPrimaryRebate();
        if (dateOfBirth == null) {
            return rebate;
        }
        int age = java.time.Period.between(dateOfBirth, paymentDate).getYears();
        if (age >= 65) {
            rebate = rebate.add(config.getSecondaryRebate());
        }
        if (age >= 75) {
            rebate = rebate.add(config.getTertiaryRebate());
        }
        return rebate;
    }
}
