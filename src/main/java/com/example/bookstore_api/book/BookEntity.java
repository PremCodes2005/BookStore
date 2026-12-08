package com.example.bookstore_api.book;

import com.example.bookstore_api.author.AuthorEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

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
}   