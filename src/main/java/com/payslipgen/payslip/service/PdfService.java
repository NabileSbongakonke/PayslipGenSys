package com.payslipgen.payslip.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.payslipgen.payslip.entity.Payslip;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class PdfService {
    private final TemplateEngine templateEngine;
    private final CompanySettingsService companySettingsService;

    public byte[] generatePayslipPdf(Payslip payslip) {
        Context context = new Context();
        context.setVariable("payslip", payslip);
        context.setVariable("company", companySettingsService.getSettings());
        String html = templateEngine.process("pdf/payslip-pdf", context);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Could not generate payslip PDF", ex);
        }
    }
}
