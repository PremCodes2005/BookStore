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
    @Positive(message = "Published year must be greater than 0") Integer publishedYear
) {}

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public Collection<Book> getAllBooks() {
        return bookService.findAll();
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
        request.publishedYear()
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (!bookService.deleteById(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

}