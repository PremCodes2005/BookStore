package com.example.bookstore_api.cart;

import com.example.bookstore_api.book.BookEntity;
import com.example.bookstore_api.book.BookPricingService;
import com.example.bookstore_api.book.BookRepository;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    public record CartItemResponse(
        Long bookId,
        String title,
        String author,
        String edition,
        String isbn,
        int quantity,
        BigDecimal unitEffectivePrice,
        BigDecimal gstPercentage,
        BigDecimal lineBaseAmount,
        BigDecimal lineGstAmount
    ) {}

    public record CartResponse(
        Long cartId,
        String username,
        List<CartItemResponse> items,
        BigDecimal baseAmount,
        BigDecimal gstAmount,
        BigDecimal totalAmount
    ) {}

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookPricingService pricingService;

    public CartService(
        CartRepository cartRepository,
        BookRepository bookRepository,
        UserRepository userRepository,
        BookPricingService pricingService
    ) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
    }

    @Transactional
    public CartResponse getCart(String username) {
        CartEntity cart = getOrCreateCart(username);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse addItem(String username, Long bookId, int quantity) {
        CartEntity cart = getOrCreateCart(username);
        BookEntity book = bookRepository.findById(bookId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found with id: " + bookId));

        CartItemEntity existing = cart.getItems().stream()
            .filter(i -> i.getBook().getId().equals(bookId))
            .findFirst()
            .orElse(null);

        int newQty = (existing != null ? existing.getQuantity() : 0) + quantity;
        if (book.getQuantity() < newQty) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for book: " + book.getTitle());
        }

        if (existing != null) {
            existing.setQuantity(newQty);
        } else {
            cart.getItems().add(new CartItemEntity(cart, book, quantity));
        }
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse removeItem(String username, Long bookId) {
        CartEntity cart = getOrCreateCart(username);
        cart.getItems().removeIf(i -> i.getBook().getId().equals(bookId));
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(String username) {
        CartEntity cart = getOrCreateCart(username);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private CartEntity getOrCreateCart(String username) {
        return cartRepository.findByUser_Username(username)
            .orElseGet(() -> {
                UserEntity user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username));
                return cartRepository.save(new CartEntity(user));
            });
    }

    private CartResponse toResponse(CartEntity cart) {
        BigDecimal totalBase = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        List<CartItemResponse> itemResponses = new java.util.ArrayList<>();

        for (CartItemEntity item : cart.getItems()) {
            BookEntity book = item.getBook();
            BigDecimal unitPrice = pricingService.computeEffectivePrice(book);
            BigDecimal lineBase = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal lineGst = pricingService.computeGstAmount(lineBase, book.getGstPercentage());
            totalBase = totalBase.add(lineBase);
            totalGst = totalGst.add(lineGst);

            itemResponses.add(new CartItemResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor().getName(),
                book.getEdition(),
                book.getIsbn(),
                item.getQuantity(),
                unitPrice,
                book.getGstPercentage(),
                lineBase,
                lineGst
            ));
        }

        return new CartResponse(
            cart.getId(),
            cart.getUser().getUsername(),
            itemResponses,
            totalBase,
            totalGst,
            totalBase.add(totalGst)
        );
    }
}
