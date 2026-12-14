package com.example.bookstore_api.book;

import com.example.bookstore_api.author.AuthorEntity;
import com.example.bookstore_api.author.AuthorRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookPricingService pricingService;

    public BookService(
        BookRepository bookRepository,
        AuthorRepository authorRepository,
        BookPricingService pricingService
    ) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.pricingService = pricingService;
    }

    @PostConstruct
    void seedInitialBooks() {
        if (bookRepository.count() == 0) {
            AuthorEntity martin = resolveAuthor("Robert C. Martin");
            AuthorEntity walls = resolveAuthor("Craig Walls");
            bookRepository.save(new BookEntity(
                "Clean Code", martin, new BigDecimal("499.00"), 1, 2008, "1st Edition", "978-0132350884"
            ));
            bookRepository.save(new BookEntity(
                "Spring in Action", walls, new BigDecimal("699.00"), 1, 2022, "6th Edition", "978-1617297571"
            ));
        }
    }

    @Transactional(readOnly = true)
    public List<Book> findAll(String sortBy, String direction, Long authorId) {
        Sort sort = buildSort(sortBy, direction);
        List<BookEntity> entities = (authorId != null)
            ? bookRepository.findByAuthor_Id(authorId, sort)
            : bookRepository.findAll(sort);
        return entities.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSortAndFilterOptions() {
        List<String> sortByOptions = List.of("title", "author", "publishedYear");
        List<String> authors = authorRepository.findAllByOrderByNameAsc().stream()
            .map(AuthorEntity::getName)
            .toList();
        List<Integer> publishedYears = bookRepository.findDistinctPublishedYears();
        return Map.of(
            "sortByOptions", sortByOptions,
            "authors", authors,
            "publishedYears", publishedYears
        );
    }

    @Transactional
    public Book create(
        String title,
        String author,
        BigDecimal price,
        Integer quantity,
        Integer publishedYear,
        String edition,
        String isbn
    ) {
        return create(title, author, price, quantity, publishedYear, edition, isbn, null, null, null, null, null, null, null);
    }

    @Transactional
    public Book create(
        String title,
        String author,
        BigDecimal price,
        Integer quantity,
        Integer publishedYear,
        String edition,
        String isbn,
        BookCondition condition,
        BigDecimal usedDiscountPercent,
        Boolean isClearance,
        BigDecimal clearanceDiscountPercent,
        BigDecimal gstPercentage,
        BigDecimal rentPricePerDay,
        Boolean isAvailableForRent
    ) {
        int qtyToAdd = (quantity != null) ? quantity : 1;
        String normalizedEdition = normalizeBlank(edition);
        String normalizedIsbn = normalizeBlank(isbn);

        if (normalizedIsbn != null) {
            Optional<BookEntity> byIsbn = bookRepository.findByIsbnIgnoreCase(normalizedIsbn);
            if (byIsbn.isPresent()) {
                BookEntity existingByIsbn = byIsbn.get();
                if (!matchesBookIdentity(existingByIsbn, title, author, normalizedEdition)) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "ISBN already exists for a different book or edition: " + normalizedIsbn
                    );
                }
                existingByIsbn.setQuantity(existingByIsbn.getQuantity() + qtyToAdd);
                return toResponse(bookRepository.save(existingByIsbn));
            }
        }

        Optional<BookEntity> existing = (normalizedEdition != null)
            ? bookRepository.findByTitleIgnoreCaseAndAuthor_NameIgnoreCaseAndEditionIgnoreCase(
                title, author, normalizedEdition
            )
            : bookRepository.findByTitleIgnoreCaseAndAuthor_NameIgnoreCaseAndEditionIsNull(title, author);

        if (existing.isPresent()) {
            BookEntity entity = existing.get();
            entity.setQuantity(entity.getQuantity() + qtyToAdd);
            if (entity.getPublishedYear() == null && publishedYear != null) {
                entity.setPublishedYear(publishedYear);
            }
            if (entity.getIsbn() == null && normalizedIsbn != null) {
                entity.setIsbn(normalizedIsbn);
            }
            return toResponse(bookRepository.save(entity));
        }

        AuthorEntity authorEntity = resolveAuthor(author);
        BookEntity newBook = new BookEntity(
            title, authorEntity, price, qtyToAdd, publishedYear, normalizedEdition, normalizedIsbn
        );
        if (condition != null) newBook.setCondition(condition);
        if (usedDiscountPercent != null) newBook.setUsedDiscountPercent(usedDiscountPercent);
        if (isClearance != null) newBook.setIsClearance(isClearance);
        if (clearanceDiscountPercent != null) newBook.setClearanceDiscountPercent(clearanceDiscountPercent);
        if (gstPercentage != null) newBook.setGstPercentage(gstPercentage);
        if (rentPricePerDay != null) newBook.setRentPricePerDay(rentPricePerDay);
        if (isAvailableForRent != null) newBook.setIsAvailableForRent(isAvailableForRent);
        BookEntity saved = bookRepository.save(newBook);
        return toResponse(saved);
    }

    @Transactional
    public List<Book> evaluateClearance(BigDecimal discountPercent) {
        BigDecimal pct = (discountPercent != null && discountPercent.compareTo(BigDecimal.ZERO) > 0)
            ? discountPercent
            : pricingService.getDefaultClearanceDiscount();
        List<BookEntity> updated = new java.util.ArrayList<>();
        for (BookEntity book : bookRepository.findAll()) {
            if (!book.getIsClearance() && pricingService.isEligibleForClearance(book)) {
                book.setIsClearance(true);
                book.setClearanceDiscountPercent(pct);
                updated.add(bookRepository.save(book));
            }
        }
        return updated.stream().map(this::toResponse).toList();
    }

    @Transactional
    public boolean deleteById(Long id) {
        if (!bookRepository.existsById(id)) {
            return false;
        }
        bookRepository.deleteById(id);
        return true;
    }

    private Sort buildSort(String sortBy, String direction) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        String property = switch (sortBy.trim().toLowerCase()) {
            case "name", "title" -> "title";
            case "author" -> "author.name";
            case "year", "publishedyear", "published_year" -> "publishedYear";
            default -> "id";
        };
        return Sort.by(dir, property);
    }

    private boolean matchesBookIdentity(BookEntity existing, String title, String author, String edition) {
        boolean sameTitle = existing.getTitle().equalsIgnoreCase(title);
        boolean sameAuthor = existing.getAuthor().getName().equalsIgnoreCase(author);
        String existingEdition = normalizeBlank(existing.getEdition());
        boolean sameEdition = (existingEdition == null && edition == null)
            || (existingEdition != null && existingEdition.equalsIgnoreCase(edition));
        return sameTitle && sameAuthor && sameEdition;
    }

    private String normalizeBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private AuthorEntity resolveAuthor(String authorName) {
        return authorRepository.findByNameIgnoreCase(authorName)
            .orElseGet(() -> authorRepository.save(new AuthorEntity(authorName)));
    }

    public Book toResponse(BookEntity entity) {
        return new Book(
            entity.getId(),
            entity.getTitle(),
            entity.getAuthor().getName(),
            entity.getPrice(),
            pricingService.computeEffectivePrice(entity),
            entity.getQuantity(),
            entity.getPublishedYear(),
            entity.getEdition(),
            entity.getIsbn(),
            entity.getCondition(),
            entity.getUsedDiscountPercent(),
            entity.getIsClearance(),
            pricingService.resolveClearanceDiscountPercent(entity),
            entity.getGstPercentage(),
            entity.getRentPricePerDay(),
            entity.getIsAvailableForRent()
        );
    }
}
