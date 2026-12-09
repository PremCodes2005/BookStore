package com.example.bookstore_api.sales;

import java.math.BigDecimal;
import java.util.List;

public record SalesDashboardResponse(
    BigDecimal totalBuyRevenue,
    BigDecimal totalRentalRevenue,
    BigDecimal totalRevenue,
    BigDecimal totalGstCollected,
    BigDecimal clearanceSalesRevenue,
    BigDecimal usedBookSalesRevenue,
    long clearanceStockCount,
    BigDecimal pendingSellRequestPayoutValue,
    long totalBooksRented,
    long activeRentals,
    List<TopBookMetric> topSellingBooks,
    List<TopBookMetric> mostRentedBooks
) {
    public record TopBookMetric(
        Long bookId,
        String title,
        String author,
        long count,
        BigDecimal revenue
    ) {}
}
