package com.example.bookstore_api.rental;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface RentalRepository extends JpaRepository<RentalEntity, Long> {
    List<RentalEntity> findByStatusIgnoreCase(String status, Sort sort);
    List<RentalEntity> findByUser_UsernameIgnoreCase(String username, Sort sort);
    List<RentalEntity> findByUser_UsernameIgnoreCaseAndStatusIgnoreCase(String username, String status, Sort sort);

    @Query("SELECT COALESCE(SUM(r.totalFee), 0) FROM RentalEntity r")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COALESCE(SUM(r.gstAmount), 0) FROM RentalEntity r")
    BigDecimal sumTotalRentalGst();

    long countByStatusIgnoreCase(String status);

    @Query("""
        SELECT r.book.id, r.book.title, r.book.author.name, COUNT(r), COALESCE(SUM(r.totalFee), 0)
        FROM RentalEntity r
        GROUP BY r.book.id, r.book.title, r.book.author.name
        ORDER BY COUNT(r) DESC, COALESCE(SUM(r.totalFee), 0) DESC
        """)
    List<Object[]> findTopRentedBooks(Pageable pageable);
}
