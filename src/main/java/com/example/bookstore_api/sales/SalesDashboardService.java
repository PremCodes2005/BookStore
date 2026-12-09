package com.example.bookstore_api.sales;

import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.book.BookRepository;
import com.example.bookstore_api.order.OrderRepository;
import com.example.bookstore_api.rental.RentalRepository;
import com.example.bookstore_api.sell.SellRequestRepository;
import com.example.bookstore_api.sell.SellRequestStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SalesDashboardService {

    private final RentalRepository rentalRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final SellRequestRepository sellRequestRepository;

    public SalesDashboardService(
        RentalRepository rentalRepository,
        OrderRepository orderRepository,
        BookRepository bookRepository,
        SellRequestRepository sellRequestRepository
    ) {
        this.rentalRepository = rentalRepository;
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.sellRequestRepository = sellRequestRepository;
    }

    @Transactional(readOnly = true)
    public SalesDashboardResponse getDashboard() {
        BigDecimal totalBuyRevenue = orderRepository.sumTotalBuyRevenue();
        BigDecimal totalRentalRevenue = rentalRepository.sumTotalRevenue();
        BigDecimal totalRevenue = totalBuyRevenue.add(totalRentalRevenue);
        BigDecimal totalGstCollected = orderRepository.sumTotalBuyGst().add(rentalRepository.sumTotalRentalGst());
        BigDecimal clearanceSalesRevenue = orderRepository.sumClearanceSalesRevenue();
        BigDecimal usedBookSalesRevenue = orderRepository.sumSalesRevenueByCondition(BookCondition.USED);
        long clearanceStockCount = bookRepository.countByIsClearanceTrue();
        BigDecimal pendingSellPayout = sellRequestRepository.sumAskingPriceByStatus(SellRequestStatus.PENDING);

        long totalRentals = rentalRepository.count();
        long activeRentals = rentalRepository.countByStatusIgnoreCase("ACTIVE");

        List<SalesDashboardResponse.TopBookMetric> topSellingBooks = mapTopMetrics(
            orderRepository.findTopSellingBooks(PageRequest.of(0, 5))
        );
        List<SalesDashboardResponse.TopBookMetric> mostRentedBooks = mapTopMetrics(
            rentalRepository.findTopRentedBooks(PageRequest.of(0, 5))
        );

        return new SalesDashboardResponse(
            totalBuyRevenue,
            totalRentalRevenue,
            totalRevenue,
            totalGstCollected,
            clearanceSalesRevenue,
            usedBookSalesRevenue,
            clearanceStockCount,
            pendingSellPayout,
            totalRentals,
            activeRentals,
            topSellingBooks,
            mostRentedBooks
        );
    }

    private List<SalesDashboardResponse.TopBookMetric> mapTopMetrics(List<Object[]> rows) {
        return rows.stream()
            .map(row -> new SalesDashboardResponse.TopBookMetric(
                (Long) row[0],
                (String) row[1],
                (String) row[2],
                ((Number) row[3]).longValue(),
                (BigDecimal) row[4]
            ))
            .toList();
    }
}
