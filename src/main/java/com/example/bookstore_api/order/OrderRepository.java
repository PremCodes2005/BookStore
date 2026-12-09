package com.example.bookstore_api.order;

import com.example.bookstore_api.book.BookCondition;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByUser_UsernameOrderByCreatedAtDesc(String username);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM OrderEntity o")
    BigDecimal sumTotalBuyRevenue();

    @Query("SELECT COALESCE(SUM(o.gstAmount), 0) FROM OrderEntity o")
    BigDecimal sumTotalBuyGst();

    @Query("SELECT COALESCE(SUM(oi.lineTotalAmount), 0) FROM OrderItemEntity oi WHERE oi.clearanceApplied = true")
    BigDecimal sumClearanceSalesRevenue();

    @Query("SELECT COALESCE(SUM(oi.lineTotalAmount), 0) FROM OrderItemEntity oi WHERE oi.bookCondition = :condition")
    BigDecimal sumSalesRevenueByCondition(@Param("condition") BookCondition condition);

    @Query("""
        SELECT oi.book.id, oi.book.title, oi.book.author.name, SUM(oi.quantity), COALESCE(SUM(oi.lineTotalAmount), 0)
        FROM OrderItemEntity oi
        GROUP BY oi.book.id, oi.book.title, oi.book.author.name
        ORDER BY SUM(oi.quantity) DESC, COALESCE(SUM(oi.lineTotalAmount), 0) DESC
        """)
    List<Object[]> findTopSellingBooks(Pageable pageable);
}
