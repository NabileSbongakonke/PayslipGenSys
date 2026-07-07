package com.payslipgen.payslip;

import com.payslipgen.payslip.config.CompanyProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CompanyProperties.class)
public class PayslipGenApplication {
    public static void main(String[] args) {
        SpringApplication.run(PayslipGenApplication.class, args);
    }
}
