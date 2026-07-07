package com.sicelinkosi.payslip.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "company")
public record CompanyProperties(
        String name,
        String addressLine1,
        String addressLine2,
        String province,
        String postalCode
) {
}
