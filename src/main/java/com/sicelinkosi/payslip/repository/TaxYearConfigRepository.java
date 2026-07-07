package com.sicelinkosi.payslip.repository;

import com.sicelinkosi.payslip.entity.TaxYearConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface TaxYearConfigRepository extends JpaRepository<TaxYearConfig, Long> {
    Optional<TaxYearConfig> findByTaxYear(Integer taxYear);
    Optional<TaxYearConfig> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate startDate, LocalDate endDate);
}
