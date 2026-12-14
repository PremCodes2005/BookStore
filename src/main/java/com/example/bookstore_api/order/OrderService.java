package com.example.bookstore_api.order;

import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.book.BookEntity;
import com.example.bookstore_api.book.BookPricingService;
import com.example.bookstore_api.book.BookRepository;
import com.example.bookstore_api.cart.CartEntity;
import com.example.bookstore_api.cart.CartItemEntity;
import com.example.bookstore_api.cart.CartRepository;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    public record OrderItemResponse(
        Long bookId,
        String title,
        String author,
        String isbn,
        int quantity,
        BigDecimal unitMrp,
        BigDecimal unitEffectivePrice,
        BigDecimal discountApplied,
        BigDecimal gstPercentage,
        BigDecimal lineBaseAmount,
        BigDecimal lineGstAmount,
        BigDecimal lineTotalAmount,
        BookCondition condition,
        Boolean clearanceApplied
    ) {}

    public record OrderResponse(
        Long id,
        String username,
        BigDecimal baseAmount,
        BigDecimal gstAmount,
        BigDecimal cgstAmount,
        BigDecimal sgstAmount,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        String status,
        List<OrderItemResponse> items
    ) {}

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookPricingService pricingService;

    public OrderService(
        OrderRepository orderRepository,
        CartRepository cartRepository,
        BookRepository bookRepository,
        UserRepository userRepository,
        BookPricingService pricingService
    ) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
    }

    @Transactional
    public OrderResponse checkout(String username) {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username));

        CartEntity cart = cartRepository.findByUser_Username(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        BigDecimal totalBase = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        LocalDateTime now = LocalDateTime.now();

        OrderEntity order = new OrderEntity(
            user, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, now, "COMPLETED"
        );

        for (CartItemEntity cartItem : cart.getItems()) {
            BookEntity book = bookRepository.findByIdForUpdate(cartItem.getBook().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

            int qty = cartItem.getQuantity();
            if (book.getQuantity() < qty) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for book: " + book.getTitle()
                );
            }

            book.setQuantity(book.getQuantity() - qty);
            book.setLastSoldAt(now);
            book.setLastActivityAt(now);
            bookRepository.save(book);

            BigDecimal unitMrp = book.getPrice();
            BigDecimal unitEffective = pricingService.computeEffectivePrice(book);
            BigDecimal discountPerUnit = unitMrp.subtract(unitEffective).max(BigDecimal.ZERO);
            BigDecimal lineBase = unitEffective.multiply(BigDecimal.valueOf(qty));
            BigDecimal lineGst = pricingService.computeGstAmount(lineBase, book.getGstPercentage());
            BigDecimal lineTotal = lineBase.add(lineGst);
            boolean clearanceApplied = pricingService.resolveClearanceDiscountPercent(book).compareTo(BigDecimal.ZERO) > 0;

            totalBase = totalBase.add(lineBase);
            totalGst = totalGst.add(lineGst);

            order.getItems().add(new OrderItemEntity(
                order,
                book,
                qty,
                unitMrp,
                unitEffective,
                discountPerUnit.multiply(BigDecimal.valueOf(qty)),
                book.getGstPercentage(),
                lineBase,
                lineGst,
                lineTotal,
                book.getCondition(),
                clearanceApplied
            ));
        }

        BigDecimal cgst = totalGst.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        BigDecimal sgst = totalGst.subtract(cgst);
        BigDecimal grandTotal = totalBase.add(totalGst);

        OrderEntity finalOrder = new OrderEntity(
            user, totalBase, totalGst, cgst, sgst, grandTotal, now, "COMPLETED"
        );
        for (OrderItemEntity item : order.getItems()) {
            finalOrder.getItems().add(new OrderItemEntity(
                finalOrder,
                item.getBook(),
                item.getQuantity(),
                item.getUnitMrp(),
                item.getUnitEffectivePrice(),
                item.getDiscountApplied(),
                item.getGstPercentage(),
                item.getLineBaseAmount(),
                item.getLineGstAmount(),
                item.getLineTotalAmount(),
                item.getBookCondition(),
                item.getClearanceApplied()
            ));
        }

        OrderEntity saved = orderRepository.save(finalOrder);
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForUser(String username) {
        return orderRepository.findByUser_UsernameOrderByCreatedAtDesc(username).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, String username, boolean canViewAll) {
        OrderEntity order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with id: " + orderId));
        if (!canViewAll && !order.getUser().getUsername().equalsIgnoreCase(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to order");
        }
        return toResponse(order);
    }

    public OrderResponse toResponse(OrderEntity order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
            .map(i -> new OrderItemResponse(
                i.getBook().getId(),
                i.getBook().getTitle(),
                i.getBook().getAuthor().getName(),
                i.getBook().getIsbn(),
                i.getQuantity(),
                i.getUnitMrp(),
                i.getUnitEffectivePrice(),
                i.getDiscountApplied(),
                i.getGstPercentage(),
                i.getLineBaseAmount(),
                i.getLineGstAmount(),
                i.getLineTotalAmount(),
                i.getBookCondition(),
                i.getClearanceApplied()
            ))
            .toList();

        return new OrderResponse(
            order.getId(),
            order.getUser().getUsername(),
            order.getBaseAmount(),
            order.getGstAmount(),
            order.getCgstAmount(),
            order.getSgstAmount(),
            order.getTotalAmount(),
            order.getCreatedAt(),
            order.getStatus(),
            itemResponses
        );
    }
}
