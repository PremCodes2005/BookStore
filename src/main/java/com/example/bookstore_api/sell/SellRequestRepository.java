package com.example.bookstore_api.sell;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface SellRequestRepository extends JpaRepository<SellRequestEntity, Long> {
    List<SellRequestEntity> findByUser_UsernameOrderByCreatedAtDesc(String username);
    List<SellRequestEntity> findByStatusOrderByCreatedAtDesc(SellRequestStatus status);

    @Query("SELECT COALESCE(SUM(s.askingPrice), 0) FROM SellRequestEntity s WHERE s.status = :status")
    BigDecimal sumAskingPriceByStatus(SellRequestStatus status);
}
