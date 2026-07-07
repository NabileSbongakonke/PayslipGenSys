package com.payslipgen.payslip.service;

import com.payslipgen.payslip.entity.User;
import com.payslipgen.payslip.enums.PayslipStatus;
import com.payslipgen.payslip.enums.UserRole;
import com.payslipgen.payslip.repository.EmployeeRepository;
import com.payslipgen.payslip.repository.PayslipRepository;
import com.payslipgen.payslip.security.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final EmployeeRepository employeeRepository;
    private final PayslipRepository payslipRepository;
    private final SecurityService securityService;

    public Map<String, Long> summary() {
        User user = securityService.currentUser();
        YearMonth now = YearMonth.now();
        if (user.getRole() == UserRole.BRANCH_ADMIN) {
            return Map.of(
                    "employees", employeeRepository.countByBranchAndActiveTrue(user.getBranch()),
                    "generatedThisMonth", payslipRepository.countByEmployeeBranchAndPayslipMonthAndPayslipYear(user.getBranch(), now.getMonthValue(), now.getYear()),
                    "draft", payslipRepository.countByEmployeeBranchAndStatus(user.getBranch(), PayslipStatus.DRAFT),
                    "finalised", payslipRepository.countByEmployeeBranchAndStatus(user.getBranch(), PayslipStatus.FINALISED),
                    "paid", payslipRepository.countByEmployeeBranchAndStatus(user.getBranch(), PayslipStatus.PAID)
            );
        }
        return Map.of(
                "employees", employeeRepository.countByActiveTrue(),
                "generatedThisMonth", payslipRepository.countByPayslipMonthAndPayslipYear(now.getMonthValue(), now.getYear()),
                "draft", payslipRepository.countByStatus(PayslipStatus.DRAFT),
                "finalised", payslipRepository.countByStatus(PayslipStatus.FINALISED),
                "paid", payslipRepository.countByStatus(PayslipStatus.PAID)
        );
    }
}
