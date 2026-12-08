package com.example.bookstore_api.book;

import com.example.bookstore_api.author.AuthorEntity;
import com.example.bookstore_api.author.AuthorRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @PostConstruct
    void seedInitialBooks() {
        if (bookRepository.count() == 0) {
            AuthorEntity martin = resolveAuthor("Robert C. Martin");
            AuthorEntity walls = resolveAuthor("Craig Walls");
            bookRepository.save(new BookEntity("Clean Code", martin, new BigDecimal("499.00"), 1, 2008));
            bookRepository.save(new BookEntity("Spring in Action", walls, new BigDecimal("699.00"), 1, 2022));
        }
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id)
            .map(this::toResponse);
    }

    @Transactional
    public Book create(String title, String author, BigDecimal price, Integer quantity, Integer publishedYear) {
        int qtyToAdd = (quantity != null) ? quantity : 1;
        Optional<BookEntity> existing = bookRepository.findByTitleIgnoreCase(title);
        if (existing.isPresent()) {
            BookEntity entity = existing.get();
            entity.setQuantity(entity.getQuantity() + qtyToAdd);
            if (entity.getPublishedYear() == null && publishedYear != null) {
                entity.setPublishedYear(publishedYear);
            }
            return toResponse(bookRepository.save(entity));
        }
        AuthorEntity authorEntity = resolveAuthor(author);
        BookEntity saved = bookRepository.save(new BookEntity(title, authorEntity, price, qtyToAdd, publishedYear));
        return toResponse(saved);
    }

    @Transactional
    public boolean deleteById(Long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }
    

    private AuthorEntity resolveAuthor(String authorName) {
        return authorRepository.findByNameIgnoreCase(authorName)
            .orElseGet(() -> authorRepository.save(new AuthorEntity(authorName)));
    }

    private Book toResponse(BookEntity entity) {
        return new Book(
            entity.getId(),
            entity.getTitle(),
            entity.getAuthor().getName(),
            entity.getPrice(),
            entity.getQuantity(),
            entity.getPublishedYear()
        );
    }
}