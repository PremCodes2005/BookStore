package com.example.bookstore_api.sell;

import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.user.UserEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sell_requests")
public class SellRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    private String isbn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookCondition condition;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal askingPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SellRequestStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    protected SellRequestEntity() {
    }

    public SellRequestEntity(
        UserEntity user,
        String title,
        String author,
        String isbn,
        BookCondition condition,
        BigDecimal askingPrice
    ) {
        this.user = user;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.condition = condition != null ? condition : BookCondition.USED;
        this.askingPrice = askingPrice;
        this.status = SellRequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public UserEntity getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public BookCondition getCondition() {
        return condition;
    }

    public BigDecimal getAskingPrice() {
        return askingPrice;
    }

    public SellRequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setStatus(SellRequestStatus status) {
        this.status = status;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
