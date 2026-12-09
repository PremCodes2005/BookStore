package com.example.bookstore_api.report;

import com.example.bookstore_api.order.OrderService;
import com.example.bookstore_api.sales.SalesDashboardResponse;
import com.example.bookstore_api.sales.SalesDashboardService;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    public static class InvoiceLineRow {
        private final String title;
        private final String isbn;
        private final Integer quantity;
        private final BigDecimal unitMrp;
        private final BigDecimal discountApplied;
        private final BigDecimal unitEffectivePrice;
        private final BigDecimal gstPercentage;
        private final BigDecimal lineGstAmount;
        private final BigDecimal lineTotalAmount;

        public InvoiceLineRow(OrderService.OrderItemResponse item) {
            this.title = item.title();
            this.isbn = item.isbn();
            this.quantity = item.quantity();
            this.unitMrp = item.unitMrp();
            this.discountApplied = item.discountApplied();
            this.unitEffectivePrice = item.unitEffectivePrice();
            this.gstPercentage = item.gstPercentage();
            this.lineGstAmount = item.lineGstAmount();
            this.lineTotalAmount = item.lineTotalAmount();
        }

        public String getTitle() { return title; }
        public String getIsbn() { return isbn; }
        public Integer getQuantity() { return quantity; }
        public BigDecimal getUnitMrp() { return unitMrp; }
        public BigDecimal getDiscountApplied() { return discountApplied; }
        public BigDecimal getUnitEffectivePrice() { return unitEffectivePrice; }
        public BigDecimal getGstPercentage() { return gstPercentage; }
        public BigDecimal getLineGstAmount() { return lineGstAmount; }
        public BigDecimal getLineTotalAmount() { return lineTotalAmount; }
    }

    public static class SalesSummaryRow {
        private final String category;
        private final String title;
        private final String author;
        private final Long count;
        private final BigDecimal revenue;

        public SalesSummaryRow(String category, String title, String author, Long count, BigDecimal revenue) {
            this.category = category;
            this.title = title;
            this.author = author;
            this.count = count;
            this.revenue = revenue;
        }

        public String getCategory() { return category; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public Long getCount() { return count; }
        public BigDecimal getRevenue() { return revenue; }
    }

    private final OrderService orderService;
    private final SalesDashboardService salesDashboardService;

    public ReportService(OrderService orderService, SalesDashboardService salesDashboardService) {
        this.orderService = orderService;
        this.salesDashboardService = salesDashboardService;
    }

    public byte[] exportOrderInvoicePdf(Long orderId, String username, boolean canViewAll) {
        OrderService.OrderResponse order = orderService.getOrderById(orderId, username, canViewAll);

        Map<String, Object> params = new HashMap<>();
        params.put("orderId", order.id());
        params.put("customerName", order.username());
        params.put("orderDate", order.createdAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        params.put("baseAmount", order.baseAmount());
        params.put("cgstAmount", order.cgstAmount());
        params.put("sgstAmount", order.sgstAmount());
        params.put("gstAmount", order.gstAmount());
        params.put("totalAmount", order.totalAmount());

        List<InvoiceLineRow> rows = order.items().stream().map(InvoiceLineRow::new).toList();
        return renderPdf("reports/gst_invoice.jrxml", params, rows);
    }

    public byte[] exportSalesSummaryPdf() {
        SalesDashboardResponse dashboard = salesDashboardService.getDashboard();

        Map<String, Object> params = new HashMap<>();
        params.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        params.put("totalBuyRevenue", dashboard.totalBuyRevenue());
        params.put("totalRentalRevenue", dashboard.totalRentalRevenue());
        params.put("totalRevenue", dashboard.totalRevenue());
        params.put("totalGstCollected", dashboard.totalGstCollected());
        params.put("clearanceSalesRevenue", dashboard.clearanceSalesRevenue());
        params.put("usedBookSalesRevenue", dashboard.usedBookSalesRevenue());
        params.put("activeRentals", dashboard.activeRentals());

        List<SalesSummaryRow> rows = new ArrayList<>();
        for (SalesDashboardResponse.TopBookMetric m : dashboard.topSellingBooks()) {
            rows.add(new SalesSummaryRow("BUY", m.title(), m.author(), m.count(), m.revenue()));
        }
        for (SalesDashboardResponse.TopBookMetric m : dashboard.mostRentedBooks()) {
            rows.add(new SalesSummaryRow("RENTAL", m.title(), m.author(), m.count(), m.revenue()));
        }
        if (rows.isEmpty()) {
            rows.add(new SalesSummaryRow("NONE", "No transactions yet", "-", 0L, BigDecimal.ZERO));
        }
        return renderPdf("reports/sales_gst_summary.jrxml", params, rows);
    }

    private byte[] renderPdf(String templatePath, Map<String, Object> params, List<?> rows) {
        try (InputStream is = new ClassPathResource(templatePath).getInputStream()) {
            JasperReport jasperReport = JasperCompileManager.compileReport(is);
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(rows);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate PDF report: " + templatePath, ex);
        }
    }
}
