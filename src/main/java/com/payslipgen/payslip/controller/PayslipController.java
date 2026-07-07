package com.payslipgen.payslip.controller;

import com.payslipgen.payslip.dto.PayslipForm;
import com.payslipgen.payslip.entity.Employee;
import com.payslipgen.payslip.entity.Payslip;
import com.payslipgen.payslip.enums.PayslipStatus;
import com.payslipgen.payslip.service.EmployeeService;
import com.payslipgen.payslip.service.CompanySettingsService;
import com.payslipgen.payslip.service.PayslipCalculationService;
import com.payslipgen.payslip.service.PayslipService;
import com.payslipgen.payslip.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequiredArgsConstructor
@RequestMapping("/payslips")
public class PayslipController {
    private final PayslipService payslipService;
    private final EmployeeService employeeService;
    private final CompanySettingsService companySettingsService;
    private final PayslipCalculationService calculationService;
    private final PdfService pdfService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("payslips", payslipService.findAllVisiblePayslips());
        model.addAttribute("companyDetailsConfigured", companySettingsService.isConfigured());
        return "payslips/list";
    }

    @GetMapping("/new")
    public String newPayslip(@RequestParam(required = false) Long employeeId, Model model, RedirectAttributes redirectAttributes) {
        if (!companySettingsService.isConfigured()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Company details must be set before creating payslips.");
            return "redirect:/payslips";
        }
        PayslipForm form = new PayslipForm();
        YearMonth now = YearMonth.now();
        form.setPaymentDate(LocalDate.now());
        form.setPayslipMonth(now.getMonthValue());
        form.setPayslipYear(now.getYear());
        form.setEmployeeId(employeeId);
        model.addAttribute("form", form);
        addFormModel(model, null);
        return "payslips/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") PayslipForm form, @RequestParam String action, Model model) {
        try {
            companySettingsService.requireConfigured();
        } catch (IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("form", form);
            addFormModel(model, null);
            return "payslips/form";
        }
        Payslip payslip = toPayslip(form, null);
        if ("calculate".equals(action)) {
            calculationService.calculatePayslipTotals(payslip, form.isOverridePaye(), form.isOverrideUif());
            model.addAttribute("form", toForm(payslip));
            addFormModel(model, null);
            return "payslips/form";
        }
        if ("finalise".equals(action)) {
            payslip.setStatus(PayslipStatus.FINALISED);
        }
        try {
            Payslip saved = payslipService.createPayslip(payslip, form.isOverridePaye(), form.isOverrideUif());
            return "redirect:/payslips/" + saved.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("form", form);
            addFormModel(model, null);
            return "payslips/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("payslip", payslipService.findPayslipById(id));
        model.addAttribute("company", companySettingsService.getSettings());
        return "payslips/view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Payslip payslip = payslipService.findPayslipById(id);
        model.addAttribute("form", toForm(payslip));
        addFormModel(model, payslip);
        return "payslips/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") PayslipForm form, @RequestParam String action, Model model) {
        Payslip payslip = toPayslip(form, id);
        if ("calculate".equals(action)) {
            calculationService.calculatePayslipTotals(payslip, form.isOverridePaye(), form.isOverrideUif());
            model.addAttribute("form", toForm(payslip));
            addFormModel(model, payslipService.findPayslipById(id));
            return "payslips/form";
        }
        try {
            Payslip saved = payslipService.updatePayslip(id, payslip, form.isOverridePaye(), form.isOverrideUif());
            if ("finalise".equals(action)) {
                saved = payslipService.finalisePayslip(saved.getId());
            }
            return "redirect:/payslips/" + saved.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("form", form);
            addFormModel(model, payslipService.findPayslipById(id));
            return "payslips/form";
        }
    }

    @PostMapping("/{id}/copy-next-month")
    public String copyNextMonth(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!companySettingsService.isConfigured()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Company details must be set before creating payslips.");
            return "redirect:/payslips/" + id;
        }
        Payslip copy = payslipService.copyPayslipToNextMonth(id);
        return "redirect:/payslips/" + copy.getId();
    }

    @PostMapping("/{id}/finalise")
    public String finalise(@PathVariable Long id) {
        payslipService.finalisePayslip(id);
        return "redirect:/payslips/" + id;
    }

    @PostMapping("/{id}/mark-paid")
    public String markPaid(@PathVariable Long id) {
        payslipService.markPayslipAsPaid(id);
        return "redirect:/payslips/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        payslipService.deletePayslip(id);
        return "redirect:/payslips";
    }

    @GetMapping("/{id}/download-pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Payslip payslip = payslipService.findPayslipById(id);
        byte[] pdf = pdfService.generatePayslipPdf(payslip);
        String filename = "payslip-" + payslip.getEmployee().getId() + "-" + payslip.getPayslipYear() + "-" + payslip.getPayslipMonth() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(pdf);
    }

    private void addFormModel(Model model, Payslip payslip) {
        model.addAttribute("employees", employeeService.findAllEmployees());
        model.addAttribute("payslipId", payslip == null ? null : payslip.getId());
    }

    private Payslip toPayslip(PayslipForm form, Long id) {
        Payslip payslip = id == null ? new Payslip() : payslipService.findPayslipById(id);
        Employee employee = employeeService.findEmployeeById(form.getEmployeeId());
        payslip.setEmployee(employee);
        payslip.setPaymentDate(form.getPaymentDate());
        payslip.setPayslipMonth(form.getPayslipMonth());
        payslip.setPayslipYear(form.getPayslipYear());
        payslip.setCostToCompany(form.getCostToCompany());
        payslip.setGrossSalary(form.getGrossSalary());
        payslip.setPaye(form.getPaye());
        payslip.setUif(form.getUif());
        payslip.setTotalEarnings(form.getTotalEarnings());
        payslip.setTotalDeductions(form.getTotalDeductions());
        payslip.setNettPay(form.getNettPay());
        payslip.setStatus(form.getStatus());
        return payslip;
    }

    private PayslipForm toForm(Payslip payslip) {
        PayslipForm form = new PayslipForm();
        form.setEmployeeId(payslip.getEmployee().getId());
        form.setPaymentDate(payslip.getPaymentDate());
        form.setPayslipMonth(payslip.getPayslipMonth());
        form.setPayslipYear(payslip.getPayslipYear());
        form.setCostToCompany(payslip.getCostToCompany());
        form.setGrossSalary(payslip.getGrossSalary());
        form.setPaye(payslip.getPaye());
        form.setUif(payslip.getUif());
        form.setTotalEarnings(payslip.getTotalEarnings());
        form.setTotalDeductions(payslip.getTotalDeductions());
        form.setNettPay(payslip.getNettPay());
        form.setStatus(payslip.getStatus());
        return form;
    }
}
