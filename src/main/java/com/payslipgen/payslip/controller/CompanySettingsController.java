package com.payslipgen.payslip.controller;

import com.payslipgen.payslip.dto.CompanySettingsForm;
import com.payslipgen.payslip.service.CompanySettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/settings/company")
public class CompanySettingsController {
    private final CompanySettingsService companySettingsService;

    @GetMapping
    public String edit(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", companySettingsService.toForm(companySettingsService.getSettings()));
        }
        return "settings/company";
    }

    @PostMapping
    public String update(
            @Valid @ModelAttribute("form") CompanySettingsForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "settings/company";
        }
        companySettingsService.updateSettings(form);
        redirectAttributes.addFlashAttribute("successMessage", "Company settings saved.");
        return "redirect:/settings/company";
    }
}
