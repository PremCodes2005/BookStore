package com.example.bookstore_api.author;

import com.example.bookstore_api.book.Book;
import com.example.bookstore_api.book.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorRepository authorRepository;
    private final BookService bookService;

    public AuthorController(AuthorRepository authorRepository, BookService bookService) {
        this.authorRepository = authorRepository;
        this.bookService = bookService;
    }

    @GetMapping
    public List<AuthorEntity> getAllAuthors() {
        return authorRepository.findAllByOrderByNameAsc();
    }

    @GetMapping("/{id}/books")
    public ResponseEntity<List<Book>> getBooksByAuthor(
        @PathVariable Long id,
        @RequestParam(required = false) String sortBy,
        @RequestParam(defaultValue = "asc") String dir,
        @RequestParam(required = false) String direction
    ) {
        if (!authorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        String effectiveDir = (direction != null && !direction.isBlank()) ? direction : dir;
        return ResponseEntity.ok(bookService.findAll(sortBy, effectiveDir, id));
    }
}
