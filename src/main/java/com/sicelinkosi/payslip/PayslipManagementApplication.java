package com.sicelinkosi.payslip;

import com.sicelinkosi.payslip.config.CompanyProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CompanyProperties.class)
public class PayslipManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(PayslipManagementApplication.class, args);
    }
}
