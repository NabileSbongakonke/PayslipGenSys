package com.sicelinkosi.payslip.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import java.util.Locale;

@Configuration
public class LocaleConfig {
    private static final Locale SOUTH_AFRICA = Locale.forLanguageTag("en-ZA");

    @PostConstruct
    void setDefaultLocale() {
        Locale.setDefault(SOUTH_AFRICA);
    }

    @Bean
    LocaleResolver localeResolver() {
        return new FixedLocaleResolver(SOUTH_AFRICA);
    }
}
