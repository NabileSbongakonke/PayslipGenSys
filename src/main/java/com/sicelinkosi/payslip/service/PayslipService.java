package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.entity.User;
import com.sicelinkosi.payslip.enums.PayslipStatus;
import com.sicelinkosi.payslip.enums.UserRole;
import com.sicelinkosi.payslip.repository.EmployeeRepository;
import com.sicelinkosi.payslip.repository.PayslipRepository;
import com.sicelinkosi.payslip.security.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayslipService {
    private final PayslipRepository payslipRepository;
    private final EmployeeRepository employeeRepository;
    private final PayslipCalculationService calculationService;
    private final SecurityService securityService;

    @Transactional
    public Payslip createPayslip(Payslip payslip, boolean overridePaye, boolean overrideUif) {
        Employee employee = employeeRepository.findById(payslip.getEmployee().getId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        securityService.requireCanCreatePayslip(employee);
        preventDuplicatePayslip(employee.getId(), payslip.getPayslipMonth(), payslip.getPayslipYear(), null);
        payslip.setEmployee(employee);
        payslip.setStatus(payslip.getStatus() == null ? PayslipStatus.DRAFT : payslip.getStatus());
        User currentUser = securityService.currentUser();
        payslip.setCreatedBy(currentUser);
        payslip.setUpdatedBy(currentUser);
        calculationService.calculatePayslipTotals(payslip, overridePaye, overrideUif);
        return payslipRepository.save(payslip);
    }

    @Transactional
    public Payslip updatePayslip(Long id, Payslip updates, boolean overridePaye, boolean overrideUif) {
        Payslip payslip = findPayslipById(id);
        securityService.requireCanEditPayslip(payslip);
        preventFinalisedEdit(payslip);
        preventDuplicatePayslip(payslip.getEmployee().getId(), updates.getPayslipMonth(), updates.getPayslipYear(), payslip.getId());
        payslip.setPaymentDate(updates.getPaymentDate());
        payslip.setPayslipMonth(updates.getPayslipMonth());
        payslip.setPayslipYear(updates.getPayslipYear());
        payslip.setCostToCompany(updates.getCostToCompany());
        payslip.setGrossSalary(updates.getGrossSalary());
        payslip.setPaye(updates.getPaye());
        payslip.setUif(updates.getUif());
        payslip.setUpdatedBy(securityService.currentUser());
        calculationService.calculatePayslipTotals(payslip, overridePaye, overrideUif);
        return payslipRepository.save(payslip);
    }

    public Payslip findPayslipById(Long id) {
        Payslip payslip = payslipRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payslip not found"));
        securityService.requireCanViewPayslip(payslip);
        return payslip;
    }

    public List<Payslip> findAllVisiblePayslips() {
        User user = securityService.currentUser();
        if (securityService.isHeadOffice(user)) {
            return payslipRepository.findAll();
        }
        if (user.getRole() == UserRole.BRANCH_ADMIN) {
            return payslipRepository.findByEmployeeBranchOrderByPayslipYearDescPayslipMonthDesc(user.getBranch());
        }
        if (user.getEmployeeId() == null) {
            return List.of();
        }
        Employee employee = employeeRepository.findById(user.getEmployeeId()).orElseThrow();
        return payslipRepository.findByEmployeeOrderByPayslipYearDescPayslipMonthDesc(employee);
    }

    public List<Payslip> findPayslipsByEmployee(Employee employee) {
        securityService.requireCanViewEmployee(employee);
        return payslipRepository.findByEmployeeOrderByPayslipYearDescPayslipMonthDesc(employee);
    }

    public List<Payslip> findPayslipsByMonthAndYear(Integer month, Integer year) {
        User user = securityService.currentUser();
        return payslipRepository.findByPayslipMonthAndPayslipYear(month, year).stream()
                .filter(payslip -> securityService.isHeadOffice(user)
                        || (user.getRole() == UserRole.BRANCH_ADMIN && payslip.getEmployee().getBranch().equalsIgnoreCase(user.getBranch()))
                        || (user.getRole() == UserRole.EMPLOYEE && payslip.getEmployee().getId().equals(user.getEmployeeId())))
                .toList();
    }

    @Transactional
    public Payslip finalisePayslip(Long id) {
        Payslip payslip = findPayslipById(id);
        securityService.requireCanEditPayslip(payslip);
        payslip.setStatus(PayslipStatus.FINALISED);
        payslip.setUpdatedBy(securityService.currentUser());
        return payslipRepository.save(payslip);
    }

    @Transactional
    public Payslip markPayslipAsPaid(Long id) {
        Payslip payslip = findPayslipById(id);
        securityService.requireCanEditPayslip(payslip);
        payslip.setStatus(PayslipStatus.PAID);
        payslip.setUpdatedBy(securityService.currentUser());
        return payslipRepository.save(payslip);
    }

    @Transactional
    public Payslip copyPayslipToNextMonth(Long id) {
        Payslip source = findPayslipById(id);
        securityService.requireCanCreatePayslip(source.getEmployee());
        YearMonth next = YearMonth.of(source.getPayslipYear(), source.getPayslipMonth()).plusMonths(1);
        preventDuplicatePayslip(source.getEmployee().getId(), next.getMonthValue(), next.getYear(), null);

        Payslip copy = new Payslip();
        copy.setEmployee(source.getEmployee());
        copy.setPaymentDate(next.atEndOfMonth());
        copy.setPayslipMonth(next.getMonthValue());
        copy.setPayslipYear(next.getYear());
        copy.setCostToCompany(source.getCostToCompany());
        copy.setGrossSalary(source.getGrossSalary());
        copy.setStatus(PayslipStatus.DRAFT);
        copy.setCreatedBy(securityService.currentUser());
        copy.setUpdatedBy(securityService.currentUser());
        calculationService.calculatePayslipTotals(copy, false, false);
        return payslipRepository.save(copy);
    }

    public void preventDuplicatePayslip(Long employeeId, Integer month, Integer year, Long currentPayslipId) {
        payslipRepository.findByEmployeeIdAndPayslipMonthAndPayslipYear(employeeId, month, year)
                .filter(existing -> currentPayslipId == null || !existing.getId().equals(currentPayslipId))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("A payslip already exists for this employee, month and year");
                });
    }

    public void deletePayslip(Long id) {
        Payslip payslip = findPayslipById(id);
        if (securityService.currentUser().getRole() != UserRole.SUPER_ADMIN) {
            throw new AccessDeniedException("Only SUPER_ADMIN can delete payslips");
        }
        payslipRepository.delete(payslip);
    }

    private void preventFinalisedEdit(Payslip payslip) {
        if (payslip.getStatus() != PayslipStatus.DRAFT && securityService.currentUser().getRole() != UserRole.SUPER_ADMIN) {
            throw new AccessDeniedException("Only SUPER_ADMIN can edit finalised or paid payslips");
        }
    }
}
