package com.sicelinkosi.payslip.repository;

import com.sicelinkosi.payslip.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByBranchOrderByEmployeeNameAsc(String branch);
    long countByActiveTrue();
    long countByBranchAndActiveTrue(String branch);
}
