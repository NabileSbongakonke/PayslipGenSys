package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.entity.TaxYearConfig;
import com.sicelinkosi.payslip.repository.TaxYearConfigRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PayslipCalculationServiceTest {
    @Autowired
    private PayslipCalculationService calculationService;

    @Autowired
    private TaxYearConfigRepository taxYearConfigRepository;

    @Test
    void calculatesPayeUifAndNetPayForTaxYear2027() {
        Employee employee = new Employee();
        employee.setEmployeeName("Test Employee");
        employee.setBranch("Flagstaff");

        Payslip payslip = new Payslip();
        payslip.setEmployee(employee);
        payslip.setPaymentDate(LocalDate.of(2026, 3, 31));
        payslip.setPayslipMonth(3);
        payslip.setPayslipYear(2026);
        payslip.setGrossSalary(new BigDecimal("20000.00"));
        payslip.setCostToCompany(new BigDecimal("20000.00"));

        calculationService.calculatePayslipTotals(payslip, false, false);

        assertThat(payslip.getTaxYear()).isEqualTo(2027);
        assertThat(payslip.getPaye()).isEqualByComparingTo("2115.00");
        assertThat(payslip.getUif()).isEqualByComparingTo("177.12");
        assertThat(payslip.getTotalDeductions()).isEqualByComparingTo("2292.12");
        assertThat(payslip.getNettPay()).isEqualByComparingTo("17707.88");
    }

    @Test
    void capsUifAtTheMonthlyMaximum() {
        TaxYearConfig config = taxYearConfigRepository.findByTaxYear(2027).orElseThrow();

        assertThat(calculationService.calculateUIF(new BigDecimal("17712.00"), config)).isEqualByComparingTo("177.12");
        assertThat(calculationService.calculateUIF(new BigDecimal("25000.00"), config)).isEqualByComparingTo("177.12");
        assertThat(calculationService.calculateUIF(new BigDecimal("10000.00"), config)).isEqualByComparingTo("100.00");
    }
}
