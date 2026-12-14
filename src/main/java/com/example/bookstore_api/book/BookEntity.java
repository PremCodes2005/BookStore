package com.example.bookstore_api.book;

import com.example.bookstore_api.author.AuthorEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AuthorEntity author;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int quantity;

    private Integer publishedYear;

    private String edition;

    @Column(unique = true)
    private String isbn;

    @Enumerated(EnumType.STRING)
    private BookCondition condition = BookCondition.NEW;

    @Column(precision = 5, scale = 2)
    private BigDecimal usedDiscountPercent = BigDecimal.ZERO;

    private LocalDateTime createdAt;

    private LocalDateTime lastSoldAt;

    private LocalDateTime lastActivityAt;

    private Boolean isClearance = false;

    @Column(precision = 5, scale = 2)
    private BigDecimal clearanceDiscountPercent = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal gstPercentage = new BigDecimal("5.00");

    @Column(precision = 10, scale = 2)
    private BigDecimal rentPricePerDay = new BigDecimal("20.00");

    private Boolean isAvailableForRent = true;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (condition == null) {
            condition = BookCondition.NEW;
        }
        if (usedDiscountPercent == null) {
            usedDiscountPercent = BigDecimal.ZERO;
        }
        if (isClearance == null) {
            isClearance = false;
        }
        if (clearanceDiscountPercent == null) {
            clearanceDiscountPercent = BigDecimal.ZERO;
        }
        if (gstPercentage == null) {
            gstPercentage = new BigDecimal("5.00");
        }
        if (rentPricePerDay == null) {
            rentPricePerDay = new BigDecimal("20.00");
        }
        if (isAvailableForRent == null) {
            isAvailableForRent = true;
        }
    }

    protected BookEntity() {
    }

    public BookEntity(
        String title,
        AuthorEntity author,
        BigDecimal price,
        int quantity,
        Integer publishedYear,
        String edition,
        String isbn
    ) {
        this.title = title;
        this.author = author;
        this.price = price;
        this.quantity = quantity;
        this.publishedYear = publishedYear;
        this.edition = edition;
        this.isbn = isbn;
    }
    

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public AuthorEntity getAuthor() {
        return author;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public String getEdition() {
        return edition;
    }

    public String getIsbn() {
        return isbn;
    }

    public BookCondition getCondition() {
        return condition != null ? condition : BookCondition.NEW;
    }

    public BigDecimal getUsedDiscountPercent() {
        return usedDiscountPercent != null ? usedDiscountPercent : BigDecimal.ZERO;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastSoldAt() {
        return lastSoldAt;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public Boolean getIsClearance() {
        return Boolean.TRUE.equals(isClearance);
    }

    public BigDecimal getClearanceDiscountPercent() {
        return clearanceDiscountPercent != null ? clearanceDiscountPercent : BigDecimal.ZERO;
    }

    public BigDecimal getGstPercentage() {
        return gstPercentage != null ? gstPercentage : new BigDecimal("5.00");
    }

    public BigDecimal getRentPricePerDay() {
        return rentPricePerDay != null ? rentPricePerDay : new BigDecimal("20.00");
    }

    public Boolean getIsAvailableForRent() {
        return isAvailableForRent == null || isAvailableForRent;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(AuthorEntity author) {
        this.author = author;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setCondition(BookCondition condition) {
        this.condition = condition;
    }

    public void setUsedDiscountPercent(BigDecimal usedDiscountPercent) {
        this.usedDiscountPercent = usedDiscountPercent;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setLastSoldAt(LocalDateTime lastSoldAt) {
        this.lastSoldAt = lastSoldAt;
    }

    public void setLastActivityAt(LocalDateTime lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }

    public void setIsClearance(Boolean isClearance) {
        this.isClearance = isClearance;
    }

    public void setClearanceDiscountPercent(BigDecimal clearanceDiscountPercent) {
        this.clearanceDiscountPercent = clearanceDiscountPercent;
    }

    public void setGstPercentage(BigDecimal gstPercentage) {
        this.gstPercentage = gstPercentage;
    }

    public void setRentPricePerDay(BigDecimal rentPricePerDay) {
        this.rentPricePerDay = rentPricePerDay;
    }

    public void setIsAvailableForRent(Boolean isAvailableForRent) {
        this.isAvailableForRent = isAvailableForRent;
    }
}   