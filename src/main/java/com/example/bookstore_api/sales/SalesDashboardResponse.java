package com.example.bookstore_api.sales;

import java.math.BigDecimal;
import java.util.List;

public record SalesDashboardResponse(
    BigDecimal totalRevenue,
    long totalBooksRented,
    long activeRentals,
    List<TopBookMetric> topSellingBooks
) {
    public record TopBookMetric(
        Long bookId,
        String title,
        String author,
        long rentalCount,
        BigDecimal revenue
    ) {}
}
