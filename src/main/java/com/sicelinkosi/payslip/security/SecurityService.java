package com.sicelinkosi.payslip.security;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.entity.User;
import com.sicelinkosi.payslip.enums.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SecurityService {
    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUserDetails details)) {
            throw new AccessDeniedException("Authenticated user required");
        }
        return details.user();
    }

    public boolean isHeadOffice(User user) {
        return user.getRole() == UserRole.SUPER_ADMIN || user.getRole() == UserRole.HEAD_OFFICE_ADMIN;
    }

    public void requireCanViewEmployee(Employee employee) {
        User user = currentUser();
        if (isHeadOffice(user)) {
            return;
        }
        if (user.getRole() == UserRole.BRANCH_ADMIN && employee.getBranch().equalsIgnoreCase(user.getBranch())) {
            return;
        }
        if (user.getRole() == UserRole.EMPLOYEE && employee.getId().equals(user.getEmployeeId())) {
            return;
        }
        throw new AccessDeniedException("You cannot access this employee");
    }

    public void requireCanManageEmployee(Employee employee) {
        User user = currentUser();
        if (isHeadOffice(user)) {
            return;
        }
        if (user.getRole() == UserRole.BRANCH_ADMIN && employee.getBranch().equalsIgnoreCase(user.getBranch())) {
            return;
        }
        throw new AccessDeniedException("You cannot manage this employee");
    }

    public void requireCanCreatePayslip(Employee employee) {
        User user = currentUser();
        if (isHeadOffice(user) || (user.getRole() == UserRole.BRANCH_ADMIN && employee.getBranch().equalsIgnoreCase(user.getBranch()))) {
            return;
        }
        throw new AccessDeniedException("You cannot create payslips for this employee");
    }

    public void requireCanViewPayslip(Payslip payslip) {
        requireCanViewEmployee(payslip.getEmployee());
    }

    public void requireCanEditPayslip(Payslip payslip) {
        User user = currentUser();
        if (user.getRole() == UserRole.EMPLOYEE) {
            throw new AccessDeniedException("Employees cannot edit payslips");
        }
        requireCanCreatePayslip(payslip.getEmployee());
    }
}
