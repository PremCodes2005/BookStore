package com.example.bookstore_api.book;

import java.math.BigDecimal;

public record Book(
    Long id,
    String title,
    String author,
    BigDecimal price,
    int quantity,
    Integer publishedYear,
    String edition,
    String isbn
) {}