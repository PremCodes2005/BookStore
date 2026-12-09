package com.example.bookstore_api.sell;

import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.book.BookService;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SellRequestService {

    public record SellRequestResponse(
        Long id,
        String sellerUsername,
        String title,
        String author,
        String isbn,
        BookCondition condition,
        BigDecimal askingPrice,
        SellRequestStatus status,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
    ) {}

    private final SellRequestRepository sellRequestRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    public SellRequestService(
        SellRequestRepository sellRequestRepository,
        UserRepository userRepository,
        BookService bookService
    ) {
        this.sellRequestRepository = sellRequestRepository;
        this.userRepository = userRepository;
        this.bookService = bookService;
    }

    @Transactional
    public SellRequestResponse submit(
        String username,
        String title,
        String author,
        String isbn,
        BookCondition condition,
        BigDecimal askingPrice
    ) {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username));
        SellRequestEntity saved = sellRequestRepository.save(
            new SellRequestEntity(user, title, author, isbn, condition, askingPrice)
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SellRequestResponse> listRequests(String username, boolean canApprove) {
        List<SellRequestEntity> list = canApprove
            ? sellRequestRepository.findAll()
            : sellRequestRepository.findByUser_UsernameOrderByCreatedAtDesc(username);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional
    public SellRequestResponse approve(Long id) {
        SellRequestEntity req = sellRequestRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sell request not found: " + id));
        if (req.getStatus() != SellRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sell request already reviewed");
        }
        req.setStatus(SellRequestStatus.APPROVED);
        req.setReviewedAt(LocalDateTime.now());
        sellRequestRepository.save(req);

        bookService.create(
            req.getTitle(),
            req.getAuthor(),
            req.getAskingPrice(),
            1,
            null,
            "Used Copy",
            req.getIsbn(),
            BookCondition.USED,
            new BigDecimal("25.00"),
            false,
            BigDecimal.ZERO,
            new BigDecimal("5.00"),
            new BigDecimal("20.00"),
            true
        );
        return toResponse(req);
    }

    @Transactional
    public SellRequestResponse reject(Long id) {
        SellRequestEntity req = sellRequestRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sell request not found: " + id));
        if (req.getStatus() != SellRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sell request already reviewed");
        }
        req.setStatus(SellRequestStatus.REJECTED);
        req.setReviewedAt(LocalDateTime.now());
        return toResponse(sellRequestRepository.save(req));
    }

    private SellRequestResponse toResponse(SellRequestEntity entity) {
        return new SellRequestResponse(
            entity.getId(),
            entity.getUser().getUsername(),
            entity.getTitle(),
            entity.getAuthor(),
            entity.getIsbn(),
            entity.getCondition(),
            entity.getAskingPrice(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getReviewedAt()
        );
    }
}
