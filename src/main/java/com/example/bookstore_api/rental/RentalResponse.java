package com.example.bookstore_api.rental;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RentalResponse(
    Long id,
    Long bookId,
    String bookTitle,
    String author,
    String edition,
    String isbn,
    Integer publishedYear,
    String borrowedBy,
    int days,
    BigDecimal dailyRate,
    BigDecimal gstAmount,
    BigDecimal lateFee,
    BigDecimal totalFee,
    LocalDateTime rentedAt,
    LocalDateTime dueDate,
    LocalDateTime returnedAt,
    String status
) {}
