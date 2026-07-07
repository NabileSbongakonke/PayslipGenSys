package com.payslipgen.payslip.service;

import com.payslipgen.payslip.config.CompanyProperties;
import com.payslipgen.payslip.dto.CompanySettingsForm;
import com.payslipgen.payslip.entity.CompanySettings;
import com.payslipgen.payslip.repository.CompanySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanySettingsService {
    private final CompanySettingsRepository companySettingsRepository;
    private final CompanyProperties companyProperties;

    @Transactional
    public CompanySettings getSettings() {
        return companySettingsRepository.findAll().stream()
                .findFirst()
                .orElseGet(this::createDefaultSettings);
    }

    public CompanySettingsForm toForm(CompanySettings settings) {
        CompanySettingsForm form = new CompanySettingsForm();
        form.setName(settings.getName());
        form.setAddressLine1(settings.getAddressLine1());
        form.setAddressLine2(settings.getAddressLine2());
        form.setProvince(settings.getProvince());
        form.setPostalCode(settings.getPostalCode());
        return form;
    }

    @Transactional
    public CompanySettings updateSettings(CompanySettingsForm form) {
        CompanySettings settings = getSettings();
        settings.setName(clean(form.getName()));
        settings.setAddressLine1(clean(form.getAddressLine1()));
        settings.setAddressLine2(clean(form.getAddressLine2()));
        settings.setProvince(clean(form.getProvince()));
        settings.setPostalCode(clean(form.getPostalCode()));
        return companySettingsRepository.save(settings);
    }

    private CompanySettings createDefaultSettings() {
        CompanySettings settings = new CompanySettings();
        settings.setName(companyProperties.name());
        settings.setAddressLine1(companyProperties.addressLine1());
        settings.setAddressLine2(companyProperties.addressLine2());
        settings.setProvince(companyProperties.province());
        settings.setPostalCode(companyProperties.postalCode());
        return companySettingsRepository.save(settings);
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}
