package com.sicelinkosi.payslip.dto;

public record DashboardSummaryDto(
        long totalEmployees,
        long payslipsGeneratedThisMonth,
        long draftPayslips,
        long finalisedPayslips,
        long paidPayslips
) {
}
