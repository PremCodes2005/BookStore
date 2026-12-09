package com.example.bookstore_api.book;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class BookPricingService {

    private final int oldBookYearCutoff;
    private final int slowMovingDays;
    private final BigDecimal defaultClearanceDiscount;

    public BookPricingService(
        @Value("${bookstore.clearance.year-cutoff:2020}") int oldBookYearCutoff,
        @Value("${bookstore.clearance.slow-moving-days:90}") int slowMovingDays,
        @Value("${bookstore.clearance.default-discount:25.00}") BigDecimal defaultClearanceDiscount
    ) {
        this.oldBookYearCutoff = oldBookYearCutoff;
        this.slowMovingDays = slowMovingDays;
        this.defaultClearanceDiscount = defaultClearanceDiscount;
    }

    public BigDecimal computeEffectivePrice(BookEntity book) {
        BigDecimal base = book.getPrice() != null ? book.getPrice() : BigDecimal.ZERO;

        if (book.getCondition() == BookCondition.USED && book.getUsedDiscountPercent() != null
            && book.getUsedDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            base = applyDiscount(base, book.getUsedDiscountPercent());
        }

        BigDecimal clearancePct = resolveClearanceDiscountPercent(book);
        if (clearancePct.compareTo(BigDecimal.ZERO) > 0) {
            base = applyDiscount(base, clearancePct);
        }

        return base.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal resolveClearanceDiscountPercent(BookEntity book) {
        boolean flagged = Boolean.TRUE.equals(book.getIsClearance());
        if (flagged) {
            BigDecimal pct = book.getClearanceDiscountPercent();
            return (pct != null && pct.compareTo(BigDecimal.ZERO) > 0) ? pct : defaultClearanceDiscount;
        }
        if (isEligibleForClearance(book)) {
            return defaultClearanceDiscount;
        }
        return BigDecimal.ZERO;
    }

    public boolean isEligibleForClearance(BookEntity book) {
        if (book.getQuantity() <= 0) {
            return false;
        }
        boolean isOldByYear = book.getPublishedYear() != null && book.getPublishedYear() <= oldBookYearCutoff;
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(slowMovingDays);
        boolean isSlowMoving = book.getLastSoldAt() == null
            ? (book.getCreatedAt() == null || book.getCreatedAt().isBefore(cutoffDate) || isOldByYear)
            : book.getLastSoldAt().isBefore(cutoffDate);
        return isOldByYear && isSlowMoving;
    }

    public BigDecimal computeGstAmount(BigDecimal baseAmount, BigDecimal gstPercentage) {
        if (baseAmount == null || gstPercentage == null || gstPercentage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return baseAmount.multiply(gstPercentage)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal applyDiscount(BigDecimal amount, BigDecimal percent) {
        BigDecimal factor = BigDecimal.ONE.subtract(
            percent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
        );
        if (factor.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(factor);
    }
}
