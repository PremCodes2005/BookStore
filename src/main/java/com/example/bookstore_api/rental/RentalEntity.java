package com.example.bookstore_api.rental;

import com.example.bookstore_api.book.BookEntity;
import com.example.bookstore_api.user.UserEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rentals")
public class RentalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private BookEntity book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private int days;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalFee;

    @Column(precision = 10, scale = 2)
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal lateFee = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime rentedAt;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    private LocalDateTime returnedAt;

    @Column(nullable = false)
    private String status;

    protected RentalEntity() {
    }

    public RentalEntity(
        BookEntity book,
        UserEntity user,
        int days,
        BigDecimal dailyRate,
        BigDecimal totalFee,
        LocalDateTime rentedAt,
        LocalDateTime dueDate,
        String status
    ) {
        this.book = book;
        this.user = user;
        this.days = days;
        this.dailyRate = dailyRate;
        this.totalFee = totalFee;
        this.rentedAt = rentedAt;
        this.dueDate = dueDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public BookEntity getBook() {
        return book;
    }

    public UserEntity getUser() {
        return user;
    }

    public int getDays() {
        return days;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public BigDecimal getGstAmount() {
        return gstAmount != null ? gstAmount : BigDecimal.ZERO;
    }

    public BigDecimal getLateFee() {
        return lateFee != null ? lateFee : BigDecimal.ZERO;
    }

    public LocalDateTime getRentedAt() {
        return rentedAt;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }
}
