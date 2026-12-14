package com.example.bookstore_api.rental;

import com.example.bookstore_api.book.BookEntity;
import com.example.bookstore_api.book.BookPricingService;
import com.example.bookstore_api.book.BookRepository;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookPricingService pricingService;
    private final BigDecimal dailyRate;
    private final BigDecimal lateFeePerDay;

    public RentalService(
        RentalRepository rentalRepository,
        BookRepository bookRepository,
        UserRepository userRepository,
        BookPricingService pricingService,
        @Value("${rental.daily-rate:20.00}") BigDecimal dailyRate,
        @Value("${rental.late-fee-per-day:50.00}") BigDecimal lateFeePerDay
    ) {
        this.rentalRepository = rentalRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
        this.dailyRate = dailyRate;
        this.lateFeePerDay = lateFeePerDay;
    }

    @Transactional
    public RentalResponse rentBook(String username, Long bookId, int days) {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username));

        // Acquire row-level PESSIMISTIC_WRITE lock (SELECT ... FOR UPDATE) so concurrent requests
        // are serialized and cannot oversell limited stock.
        BookEntity book = bookRepository.findByIdForUpdate(bookId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + bookId));

        if (!book.getIsAvailableForRent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Book is not available for rent");
        }
        if (book.getQuantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is out of stock");
        }

        LocalDateTime now = LocalDateTime.now();
        book.setQuantity(book.getQuantity() - 1);
        book.setLastActivityAt(now);
        bookRepository.save(book);
        BigDecimal effectiveRate = book.getRentPricePerDay() != null ? book.getRentPricePerDay() : dailyRate;
        BigDecimal baseFee = effectiveRate.multiply(BigDecimal.valueOf(days));
        BigDecimal gstAmount = pricingService.computeGstAmount(baseFee, book.getGstPercentage());
        BigDecimal totalFee = baseFee.add(gstAmount);
        RentalEntity rental = new RentalEntity(
            book,
            user,
            days,
            effectiveRate,
            totalFee,
            now,
            now.plusDays(days),
            "ACTIVE"
        );
        rental.setGstAmount(gstAmount);
        rental.setLateFee(BigDecimal.ZERO);
        return toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse returnBook(String username, boolean isAdmin, Long rentalId) {
        RentalEntity rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rental not found with id: " + rentalId));

        if (!isAdmin && !rental.getUser().getUsername().equalsIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only return your own rented books");
        }
        if ("RETURNED".equalsIgnoreCase(rental.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book has already been returned");
        }

        BookEntity book = bookRepository.findByIdForUpdate(rental.getBook().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        book.setQuantity(book.getQuantity() + 1);
        bookRepository.save(book);

        LocalDateTime now = LocalDateTime.now();
        BigDecimal lateFee = BigDecimal.ZERO;
        if (now.isAfter(rental.getDueDate())) {
            long lateDays = Math.max(1, ChronoUnit.DAYS.between(rental.getDueDate(), now));
            lateFee = lateFeePerDay.multiply(BigDecimal.valueOf(lateDays));
        }

        rental.setLateFee(lateFee);
        rental.setTotalFee(rental.getTotalFee().add(lateFee));
        rental.setStatus("RETURNED");
        rental.setReturnedAt(now);
        return toResponse(rentalRepository.save(rental));
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getRentals(String username, String status, String sortBy, String direction) {
        Sort sort = buildSort(sortBy, direction);
        boolean hasUser = username != null && !username.isBlank();
        boolean hasStatus = status != null && !status.isBlank();

        List<RentalEntity> rentals;
        if (hasUser && hasStatus) {
            rentals = rentalRepository.findByUser_UsernameIgnoreCaseAndStatusIgnoreCase(username.trim(), status.trim(), sort);
        } else if (hasUser) {
            rentals = rentalRepository.findByUser_UsernameIgnoreCase(username.trim(), sort);
        } else if (hasStatus) {
            rentals = rentalRepository.findByStatusIgnoreCase(status.trim(), sort);
        } else {
            rentals = rentalRepository.findAll(sort);
        }
        return rentals.stream().map(this::toResponse).toList();
    }

    private Sort buildSort(String sortBy, String direction) {
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "rentedAt");
        }
        String property = switch (sortBy.trim().toLowerCase()) {
            case "user", "username", "borrowedby" -> "user.username";
            case "author" -> "book.author.name";
            case "year", "publishedyear" -> "book.publishedYear";
            case "name", "title", "booktitle" -> "book.title";
            default -> "rentedAt";
        };
        return Sort.by(dir, property);
    }

    private RentalResponse toResponse(RentalEntity rental) {
        BookEntity book = rental.getBook();
        return new RentalResponse(
            rental.getId(),
            book.getId(),
            book.getTitle(),
            book.getAuthor().getName(),
            book.getEdition(),
            book.getIsbn(),
            book.getPublishedYear(),
            rental.getUser().getUsername(),
            rental.getDays(),
            rental.getDailyRate(),
            rental.getGstAmount(),
            rental.getLateFee(),
            rental.getTotalFee(),
            rental.getRentedAt(),
            rental.getDueDate(),
            rental.getReturnedAt(),
            rental.getStatus()
        );
    }
}
