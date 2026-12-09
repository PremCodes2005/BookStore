package com.example.bookstore_api.cart;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public record AddCartItemRequest(
        @NotNull(message = "Book ID is required") Long bookId,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than 0") Integer quantity
    ) {}

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartService.CartResponse getCart(Authentication authentication) {
        return cartService.getCart(authentication.getName());
    }

    @PostMapping("/items")
    public CartService.CartResponse addItem(
        @Valid @RequestBody AddCartItemRequest request,
        Authentication authentication
    ) {
        return cartService.addItem(authentication.getName(), request.bookId(), request.quantity());
    }

    @DeleteMapping("/items/{bookId}")
    public CartService.CartResponse removeItem(@PathVariable Long bookId, Authentication authentication) {
        return cartService.removeItem(authentication.getName(), bookId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
