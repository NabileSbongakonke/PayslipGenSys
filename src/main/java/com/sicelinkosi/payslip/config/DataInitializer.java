package com.sicelinkosi.payslip.config;

import com.sicelinkosi.payslip.entity.TaxBracket;
import com.sicelinkosi.payslip.entity.TaxYearConfig;
import com.sicelinkosi.payslip.entity.User;
import com.sicelinkosi.payslip.enums.UserRole;
import com.sicelinkosi.payslip.repository.TaxYearConfigRepository;
import com.sicelinkosi.payslip.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final UserRepository userRepository;
    private final TaxYearConfigRepository taxYearConfigRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedDefaults() {
        return args -> {
            seedAdmin();
            seedTaxYear2027();
        };
    }

    private void seedAdmin() {
        if (userRepository.existsByUsername("admin")) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("System Administrator");
        admin.setRole(UserRole.SUPER_ADMIN);
        admin.setActive(true);
        userRepository.save(admin);
    }

    private void seedTaxYear2027() {
        if (taxYearConfigRepository.findByTaxYear(2027).isPresent()) {
            return;
        }
        TaxYearConfig config = new TaxYearConfig();
        config.setTaxYear(2027);
        config.setStartDate(LocalDate.of(2026, 3, 1));
        config.setEndDate(LocalDate.of(2027, 2, 28));
        config.setPrimaryRebate(money("17820"));
        config.setSecondaryRebate(money("9765"));
        config.setTertiaryRebate(money("3249"));
        config.setUnder65Threshold(money("99000"));
        config.setAge65To74Threshold(money("153250"));
        config.setAge75AndOlderThreshold(money("171300"));
        config.setUifMonthlyCeiling(money("17712"));
        config.setUifEmployeePercentage(new BigDecimal("0.01"));
        config.setUifEmployerPercentage(new BigDecimal("0.01"));
        config.setUifEmployeeMaximumContribution(money("177.12"));
        config.setUifEmployerMaximumContribution(money("177.12"));

        addBracket(config, "0", "245100", "0", "0.18", "0");
        addBracket(config, "245100.01", "383100", "44118", "0.26", "245100");
        addBracket(config, "383100.01", "530200", "79998", "0.31", "383100");
        addBracket(config, "530200.01", "695800", "125599", "0.36", "530200");
        addBracket(config, "695800.01", "887000", "185215", "0.39", "695800");
        addBracket(config, "887000.01", "1878600", "259783", "0.41", "887000");
        addBracket(config, "1878600.01", null, "666339", "0.45", "1878600");
        taxYearConfigRepository.save(config);
    }

    private void addBracket(TaxYearConfig config, String lower, String upper, String baseTax, String rate, String amountAbove) {
        TaxBracket bracket = new TaxBracket();
        bracket.setTaxYearConfig(config);
        bracket.setLowerLimit(money(lower));
        bracket.setUpperLimit(upper == null ? null : money(upper));
        bracket.setBaseTax(money(baseTax));
        bracket.setRate(new BigDecimal(rate));
        bracket.setAmountAbove(money(amountAbove));
        config.getBrackets().add(bracket);
    }

    private BigDecimal money(String value) {
        return new BigDecimal(value).setScale(2);
    }
}
