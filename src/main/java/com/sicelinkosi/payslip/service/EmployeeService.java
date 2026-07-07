package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.User;
import com.sicelinkosi.payslip.enums.UserRole;
import com.sicelinkosi.payslip.repository.EmployeeRepository;
import com.sicelinkosi.payslip.security.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final SecurityService securityService;

    public Employee createEmployee(Employee employee) {
        normalizeOptionalFields(employee);
        securityService.requireCanManageEmployee(employee);
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, Employee updates) {
        Employee employee = findEmployeeById(id);
        securityService.requireCanManageEmployee(employee);
        employee.setEmployeeName(updates.getEmployeeName());
        employee.setKnownAs(updates.getKnownAs());
        employee.setIdNumber(updates.getIdNumber());
        employee.setBusinessUnit(updates.getBusinessUnit());
        employee.setBranch(updates.getBranch());
        employee.setJobTitle(updates.getJobTitle());
        employee.setStartDate(updates.getStartDate());
        employee.setDateOfBirth(updates.getDateOfBirth());
        employee.setActive(updates.isActive());
        normalizeOptionalFields(employee);
        securityService.requireCanManageEmployee(employee);
        return employeeRepository.save(employee);
    }

    public Employee findEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        securityService.requireCanViewEmployee(employee);
        return employee;
    }

    public List<Employee> findAllEmployees() {
        User user = securityService.currentUser();
        if (securityService.isHeadOffice(user)) {
            return employeeRepository.findAll();
        }
        if (user.getRole() == UserRole.BRANCH_ADMIN) {
            return findEmployeesByBranch(user.getBranch());
        }
        return user.getEmployeeId() == null ? List.of() : List.of(findEmployeeById(user.getEmployeeId()));
    }

    public List<Employee> findEmployeesByBranch(String branch) {
        User user = securityService.currentUser();
        if (!securityService.isHeadOffice(user) && !branch.equalsIgnoreCase(user.getBranch())) {
            throw new org.springframework.security.access.AccessDeniedException("Cannot access another branch");
        }
        return employeeRepository.findByBranchOrderByEmployeeNameAsc(branch);
    }

    public void deactivateEmployee(Long id) {
        Employee employee = findEmployeeById(id);
        securityService.requireCanManageEmployee(employee);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    private void normalizeOptionalFields(Employee employee) {
        employee.setKnownAs(blankToNull(employee.getKnownAs()));
        employee.setIdNumber(blankToNull(employee.getIdNumber()));
        employee.setBusinessUnit(blankToNull(employee.getBusinessUnit()));
        employee.setJobTitle(blankToNull(employee.getJobTitle()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
