package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.enums.PayslipStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PdfServiceTest {
    @Autowired
    private PdfService pdfService;

    @Test
    void generatesPayslipPdf() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeName("Test Employee");
        employee.setBranch("Flagstaff");
        employee.setJobTitle("Administrator");

        Payslip payslip = new Payslip();
        payslip.setEmployee(employee);
        payslip.setPaymentDate(LocalDate.of(2026, 3, 31));
        payslip.setPayslipMonth(3);
        payslip.setPayslipYear(2026);
        payslip.setTaxYear(2027);
        payslip.setCostToCompany(new BigDecimal("20000.00"));
        payslip.setGrossSalary(new BigDecimal("20000.00"));
        payslip.setPaye(new BigDecimal("2115.00"));
        payslip.setUif(new BigDecimal("177.12"));
        payslip.setTotalEarnings(new BigDecimal("20000.00"));
        payslip.setTotalDeductions(new BigDecimal("2292.12"));
        payslip.setNettPay(new BigDecimal("17707.88"));
        payslip.setStatus(PayslipStatus.DRAFT);

        byte[] pdf = pdfService.generatePayslipPdf(payslip);

        assertThat(pdf).startsWith("%PDF".getBytes());
        assertThat(pdf.length).isGreaterThan(1000);
    }
}
