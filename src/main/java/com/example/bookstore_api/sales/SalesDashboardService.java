package com.example.bookstore_api.sales;

import com.example.bookstore_api.rental.RentalRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SalesDashboardService {

    private final RentalRepository rentalRepository;

    public SalesDashboardService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public SalesDashboardResponse getDashboard() {
        BigDecimal totalRevenue = rentalRepository.sumTotalRevenue();
        long totalRentals = rentalRepository.count();
        long activeRentals = rentalRepository.countByStatusIgnoreCase("ACTIVE");

        List<SalesDashboardResponse.TopBookMetric> topBooks = rentalRepository
            .findTopRentedBooks(PageRequest.of(0, 5))
            .stream()
            .map(row -> new SalesDashboardResponse.TopBookMetric(
                (Long) row[0],
                (String) row[1],
                (String) row[2],
                ((Number) row[3]).longValue(),
                (BigDecimal) row[4]
            ))
            .toList();

        return new SalesDashboardResponse(totalRevenue, totalRentals, activeRentals, topBooks);
    }
}
