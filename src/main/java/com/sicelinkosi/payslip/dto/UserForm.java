package com.sicelinkosi.payslip.dto;

import com.sicelinkosi.payslip.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserForm {
    @NotBlank
    private String username;

    private String password;

    @NotBlank
    private String fullName;

    @NotNull
    private UserRole role;

    private String branch;
    private Long employeeId;
    private boolean active = true;
}
