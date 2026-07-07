package com.sicelinkosi.payslip.repository;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.entity.Payslip;
import com.sicelinkosi.payslip.enums.PayslipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    Optional<Payslip> findByEmployeeIdAndPayslipMonthAndPayslipYear(Long employeeId, Integer payslipMonth, Integer payslipYear);
    List<Payslip> findByEmployeeOrderByPayslipYearDescPayslipMonthDesc(Employee employee);
    List<Payslip> findByPayslipMonthAndPayslipYear(Integer payslipMonth, Integer payslipYear);
    List<Payslip> findByEmployeeBranchOrderByPayslipYearDescPayslipMonthDesc(String branch);
    long countByPayslipMonthAndPayslipYear(Integer payslipMonth, Integer payslipYear);
    long countByEmployeeBranchAndPayslipMonthAndPayslipYear(String branch, Integer payslipMonth, Integer payslipYear);
    long countByStatus(PayslipStatus status);
    long countByEmployeeBranchAndStatus(String branch, PayslipStatus status);
}
