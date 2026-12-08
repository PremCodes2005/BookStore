package com.example.bookstore_api.rental;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public record RentBookRequest(
        @NotNull(message = "Book ID is required") Long bookId,
        @NotNull(message = "Days is required")
        @Positive(message = "Days must be greater than 0") Integer days
    ) {}

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping
    public ResponseEntity<RentalResponse> rentBook(
        @Valid @RequestBody RentBookRequest request,
        Authentication authentication
    ) {
        RentalResponse rental = rentalService.rentBook(
            authentication.getName(),
            request.bookId(),
            request.days()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(rental);
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<RentalResponse> returnBook(
        @PathVariable Long id,
        Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        RentalResponse returned = rentalService.returnBook(authentication.getName(), isAdmin, id);
        return ResponseEntity.ok(returned);
    }

    @GetMapping
    public List<RentalResponse> getAllRentals(
        @RequestParam(required = false) String username,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String sortBy,
        @RequestParam(defaultValue = "asc") String dir,
        @RequestParam(required = false) String direction
    ) {
        String effectiveDir = (direction != null && !direction.isBlank()) ? direction : dir;
        return rentalService.getRentals(username, status, sortBy, effectiveDir);
    }
}
