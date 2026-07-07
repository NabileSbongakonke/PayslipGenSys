package com.payslipgen.payslip.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanySettingsForm {
    @NotBlank
    private String name;

    @NotBlank
    private String addressLine1;

    private String addressLine2;

    @NotBlank
    private String province;

    @NotBlank
    private String postalCode;
}
