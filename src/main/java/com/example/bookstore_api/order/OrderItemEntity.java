package com.example.bookstore_api.order;

import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.book.BookEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitMrp;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitEffectivePrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountApplied;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstPercentage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineBaseAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineGstAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookCondition bookCondition;

    @Column(nullable = false)
    private Boolean clearanceApplied;

    protected OrderItemEntity() {
    }

    public OrderItemEntity(
        OrderEntity order,
        BookEntity book,
        int quantity,
        BigDecimal unitMrp,
        BigDecimal unitEffectivePrice,
        BigDecimal discountApplied,
        BigDecimal gstPercentage,
        BigDecimal lineBaseAmount,
        BigDecimal lineGstAmount,
        BigDecimal lineTotalAmount,
        BookCondition bookCondition,
        Boolean clearanceApplied
    ) {
        this.order = order;
        this.book = book;
        this.quantity = quantity;
        this.unitMrp = unitMrp;
        this.unitEffectivePrice = unitEffectivePrice;
        this.discountApplied = discountApplied;
        this.gstPercentage = gstPercentage;
        this.lineBaseAmount = lineBaseAmount;
        this.lineGstAmount = lineGstAmount;
        this.lineTotalAmount = lineTotalAmount;
        this.bookCondition = bookCondition;
        this.clearanceApplied = clearanceApplied;
    }

    public Long getId() {
        return id;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public BookEntity getBook() {
        return book;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitMrp() {
        return unitMrp;
    }

    public BigDecimal getUnitEffectivePrice() {
        return unitEffectivePrice;
    }

    public BigDecimal getDiscountApplied() {
        return discountApplied;
    }

    public BigDecimal getGstPercentage() {
        return gstPercentage;
    }

    public BigDecimal getLineBaseAmount() {
        return lineBaseAmount;
    }

    public BigDecimal getLineGstAmount() {
        return lineGstAmount;
    }

    public BigDecimal getLineTotalAmount() {
        return lineTotalAmount;
    }

    public BookCondition getBookCondition() {
        return bookCondition;
    }

    public Boolean getClearanceApplied() {
        return clearanceApplied;
    }
}
