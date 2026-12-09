package com.example.bookstore_api.book;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public record CreateBookRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0") BigDecimal price,
        @Positive(message = "Quantity must be greater than 0") Integer quantity,
        @Positive(message = "Published year must be greater than 0") Integer publishedYear,
        String edition,
        String isbn,
        BookCondition condition,
        BigDecimal usedDiscountPercent,
        Boolean isClearance,
        BigDecimal clearanceDiscountPercent,
        BigDecimal gstPercentage,
        BigDecimal rentPricePerDay,
        Boolean isAvailableForRent
    ) {}

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public Collection<Book> getAllBooks(
        @RequestParam(required = false) String sortBy,
        @RequestParam(defaultValue = "asc") String dir,
        @RequestParam(required = false) String direction,
        @RequestParam(required = false) Long authorId
    ) {
        String effectiveDir = (direction != null && !direction.isBlank()) ? direction : dir;
        return bookService.findAll(sortBy, effectiveDir, authorId);
    }

    @GetMapping("/sort-options")
    public Map<String, Object> getSortOptions() {
        return bookService.getSortAndFilterOptions();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookService.findById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody CreateBookRequest request) {
        Book created = bookService.create(
            request.title(),
            request.author(),
            request.price(),
            request.quantity(),
            request.publishedYear(),
            request.edition(),
            request.isbn(),
            request.condition(),
            request.usedDiscountPercent(),
            request.isClearance(),
            request.clearanceDiscountPercent(),
            request.gstPercentage(),
            request.rentPricePerDay(),
            request.isAvailableForRent()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/clearance/evaluate")
    public ResponseEntity<Map<String, Object>> evaluateClearance(
        @RequestParam(required = false) BigDecimal discountPercent
    ) {
        List<Book> flagged = bookService.evaluateClearance(discountPercent);
        return ResponseEntity.ok(Map.of(
            "flaggedCount", flagged.size(),
            "books", flagged
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (!bookService.deleteById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
