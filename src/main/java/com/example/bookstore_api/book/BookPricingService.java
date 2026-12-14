package com.example.bookstore_api.book;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class BookPricingService {

    private final int inactiveDays;
    private final BigDecimal defaultClearanceDiscount;

    public BookPricingService(
        @Value("${bookstore.clearance.inactive-days:30}") int inactiveDays,
        @Value("${bookstore.clearance.discount-percent:20.00}") BigDecimal defaultClearanceDiscount
    ) {
        this.inactiveDays = inactiveDays;
        this.defaultClearanceDiscount = defaultClearanceDiscount;
    }

    public BigDecimal getDefaultClearanceDiscount() {
        return defaultClearanceDiscount;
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
        if (Boolean.TRUE.equals(book.getIsClearance())) {
            BigDecimal pct = book.getClearanceDiscountPercent();
            return (pct != null && pct.compareTo(BigDecimal.ZERO) > 0) ? pct : defaultClearanceDiscount;
        }
        return BigDecimal.ZERO;
    }

    public boolean isEligibleForClearance(BookEntity book) {
        if (book.getQuantity() <= 0) {
            return false;
        }
        LocalDateTime lastActivity = book.getLastActivityAt() != null
            ? book.getLastActivityAt()
            : (book.getLastSoldAt() != null ? book.getLastSoldAt() : book.getCreatedAt());
        if (lastActivity == null) {
            return false;
        }
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(inactiveDays);
        return !lastActivity.isAfter(cutoffDate);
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
