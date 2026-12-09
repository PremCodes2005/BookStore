package com.example.bookstore_api.book;

import java.math.BigDecimal;

public record Book(
    Long id,
    String title,
    String author,
    BigDecimal price,
    BigDecimal effectivePrice,
    int quantity,
    Integer publishedYear,
    String edition,
    String isbn,
    BookCondition condition,
    BigDecimal usedDiscountPercent,
    Boolean isClearance,
    BigDecimal clearanceDiscountPercent,
    BigDecimal gstPercentage,
    BigDecimal rentPricePerDay,
    Boolean isAvailableForRent
) {}
