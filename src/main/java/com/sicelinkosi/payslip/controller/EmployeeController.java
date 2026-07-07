package com.sicelinkosi.payslip.controller;

import com.sicelinkosi.payslip.entity.Employee;
import com.sicelinkosi.payslip.service.EmployeeService;
import org.springframework.dao.DataIntegrityViolationException;
import com.sicelinkosi.payslip.service.PayslipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final PayslipService payslipService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees", employeeService.findAllEmployees());
        return "employees/list";
    }

    @GetMapping("/new")
    public String newEmployee(Model model) {
        model.addAttribute("employee", new Employee());
        return "employees/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute Employee employee, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employees/form";
        }
        try {
            employeeService.createEmployee(employee);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("idNumber", "duplicate", "This ID number is already linked to another employee.");
            return "employees/form";
        }
        return "redirect:/employees";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Employee employee = employeeService.findEmployeeById(id);
        model.addAttribute("employee", employee);
        model.addAttribute("payslips", payslipService.findPayslipsByEmployee(employee));
        return "employees/view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.findEmployeeById(id));
        return "employees/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Employee employee, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employees/form";
        }
        try {
            employeeService.updateEmployee(id, employee);
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("idNumber", "duplicate", "This ID number is already linked to another employee.");
            return "employees/form";
        }
        return "redirect:/employees/" + id;
    }
}
