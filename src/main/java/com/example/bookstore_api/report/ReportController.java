package com.example.bookstore_api.report;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/api/orders/{orderId}/invoice/pdf")
    public ResponseEntity<byte[]> downloadOrderInvoicePdf(
        @PathVariable Long orderId,
        Authentication authentication
    ) {
        boolean canViewAll = authentication.getAuthorities().stream()
            .anyMatch(a -> "SALES_DASHBOARD_READ".equals(a.getAuthority()));
        byte[] pdf = reportService.exportOrderInvoicePdf(orderId, authentication.getName(), canViewAll);

        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + orderId + ".pdf")
            .body(pdf);
    }

    @GetMapping("/api/reports/sales/pdf")
    public ResponseEntity<byte[]> downloadSalesSummaryPdf() {
        byte[] pdf = reportService.exportSalesSummaryPdf();
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sales-gst-summary.pdf")
            .body(pdf);
    }
}
