package com.example.bookstore_api.sell;

import com.example.bookstore_api.book.BookCondition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/sell-requests")
public class SellRequestController {

    private final SellRequestService sellRequestService;

    public record SubmitSellRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Author is required") String author,
        String isbn,
        BookCondition condition,
        @NotNull(message = "Asking price is required")
        @Positive(message = "Asking price must be greater than 0") BigDecimal askingPrice
    ) {}

    public SellRequestController(SellRequestService sellRequestService) {
        this.sellRequestService = sellRequestService;
    }

    @PostMapping
    public ResponseEntity<SellRequestService.SellRequestResponse> submit(
        @Valid @RequestBody SubmitSellRequest request,
        Authentication authentication
    ) {
        SellRequestService.SellRequestResponse created = sellRequestService.submit(
            authentication.getName(),
            request.title(),
            request.author(),
            request.isbn(),
            request.condition(),
            request.askingPrice()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<SellRequestService.SellRequestResponse> list(Authentication authentication) {
        boolean canApprove = authentication.getAuthorities().stream()
            .anyMatch(a -> "SELL_APPROVE".equals(a.getAuthority()));
        return sellRequestService.listRequests(authentication.getName(), canApprove);
    }

    @PostMapping("/{id}/approve")
    public SellRequestService.SellRequestResponse approve(@PathVariable Long id) {
        return sellRequestService.approve(id);
    }

    @PostMapping("/{id}/reject")
    public SellRequestService.SellRequestResponse reject(@PathVariable Long id) {
        return sellRequestService.reject(id);
    }
}
