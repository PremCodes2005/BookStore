package com.example.bookstore_api;

import com.example.bookstore_api.author.AuthorEntity;
import com.example.bookstore_api.author.AuthorRepository;
import com.example.bookstore_api.book.Book;
import com.example.bookstore_api.book.BookCondition;
import com.example.bookstore_api.book.BookRepository;
import com.example.bookstore_api.book.BookService;
import com.example.bookstore_api.cart.CartService;
import com.example.bookstore_api.order.OrderService;
import com.example.bookstore_api.rental.RentalRepository;
import com.example.bookstore_api.rental.RentalResponse;
import com.example.bookstore_api.rental.RentalService;
import com.example.bookstore_api.report.ReportService;
import com.example.bookstore_api.sales.SalesDashboardResponse;
import com.example.bookstore_api.sales.SalesDashboardService;
import com.example.bookstore_api.sell.SellRequestService;
import com.example.bookstore_api.sell.SellRequestStatus;
import com.example.bookstore_api.user.BookstoreUserDetailsService;
import com.example.bookstore_api.user.Permission;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookstoreApiApplicationTests {

	@Autowired
	private BookService bookService;

	@Autowired
	private AuthorRepository authorRepository;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private RentalService rentalService;

	@Autowired
	private RentalRepository rentalRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private BookstoreUserDetailsService userDetailsService;

	@Autowired
	private SalesDashboardService salesDashboardService;

	@Autowired
	private CartService cartService;

	@Autowired
	private OrderService orderService;

	@Autowired
	private SellRequestService sellRequestService;

	@Autowired
	private ReportService reportService;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void createBookWithSameTitleAuthorEditionUpdatesQuantityWithoutNewId() {
		Book first = bookService.create(
			"Effective Java", "Joshua Bloch", new BigDecimal("550.00"), 3, 2018, "3rd Edition", "978-0134685991"
		);
		Book second = bookService.create(
			"effective java", "joshua bloch", new BigDecimal("550.00"), 2, 2018, "3rd edition", "978-0134685991"
		);

		assertEquals(first.id(), second.id());
		assertEquals(first.quantity() + 2, second.quantity());
		assertEquals(2018, second.publishedYear());
		assertEquals("3rd Edition", second.edition());
		assertEquals("978-0134685991", second.isbn());
	}

	@Test
	@Transactional
	void createBookWithSameTitleButDifferentAuthorOrEditionCreatesSeparateBooks() {
		String title = "The Alchemist " + UUID.randomUUID();
		Book byAuthorA = bookService.create(
			title, "Paulo Coelho", new BigDecimal("350.00"), 2, 1988, "1st Edition", "ISBN-" + UUID.randomUUID()
		);
		Book byAuthorB = bookService.create(
			title, "Ben Jonson", new BigDecimal("400.00"), 1, 1610, "1st Edition", "ISBN-" + UUID.randomUUID()
		);
		Book edition2AuthorA = bookService.create(
			title, "Paulo Coelho", new BigDecimal("399.00"), 4, 2014, "25th Anniversary Edition", "ISBN-" + UUID.randomUUID()
		);

		assertNotEquals(byAuthorA.id(), byAuthorB.id());
		assertNotEquals(byAuthorA.id(), edition2AuthorA.id());
		assertNotEquals(byAuthorB.id(), edition2AuthorA.id());
	}

	@Test
	@Transactional
	void sortingBooksByTitleAuthorAndYearWorks() {
		List<Book> byTitle = bookService.findAll("title", "asc", null);
		List<Book> byAuthor = bookService.findAll("author", "asc", null);
		List<Book> byYearDesc = bookService.findAll("publishedYear", "desc", null);

		assertFalse(byTitle.isEmpty());
		for (int i = 1; i < byTitle.size(); i++) {
			assertTrue(byTitle.get(i - 1).title().compareToIgnoreCase(byTitle.get(i).title()) <= 0);
		}
		for (int i = 1; i < byAuthor.size(); i++) {
			assertTrue(byAuthor.get(i - 1).author().compareToIgnoreCase(byAuthor.get(i).author()) <= 0);
		}
		assertEquals(byTitle.size(), byYearDesc.size());
	}

	@Test
	@Transactional
	void rentBookCalculatesFeeAndShowsBorrowerToOtherUsers() {
		String u1 = "borrower1_" + UUID.randomUUID();
		String u2 = "borrower2_" + UUID.randomUUID();
		userRepository.save(new UserEntity(u1, passwordEncoder.encode("pass"), "USER"));
		userRepository.save(new UserEntity(u2, passwordEncoder.encode("pass"), "USER"));

		Book book = bookService.create(
			"Clean Architecture " + UUID.randomUUID(),
			"Robert C. Martin",
			new BigDecimal("500.00"),
			2,
			2017,
			"1st Edition",
			"ISBN-" + UUID.randomUUID()
		);

		RentalResponse rental1 = rentalService.rentBook(u1, book.id(), 5);
		assertEquals(0, new BigDecimal("105.00").compareTo(rental1.totalFee()));
		assertEquals(u1, rental1.borrowedBy());
		assertEquals("ACTIVE", rental1.status());

		// Another user can view all rentals and see what u1 borrowed
		List<RentalResponse> visibleRentals = rentalService.getRentals(null, "ACTIVE", "user", "asc");
		assertTrue(visibleRentals.stream().anyMatch(r -> r.id().equals(rental1.id()) && u1.equals(r.borrowedBy())));

		// Returning restores quantity
		RentalResponse returned = rentalService.returnBook(u1, false, rental1.id());
		assertEquals("RETURNED", returned.status());
		assertEquals(2, bookService.findById(book.id()).orElseThrow().quantity());
	}

	@Test
	@Transactional
	void filterBooksBySingleAuthorAndRentalsBySingleUser() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		String authorA = "AuthorA_" + suffix;
		String authorB = "AuthorB_" + suffix;
		Book b1 = bookService.create("Book1_" + suffix, authorA, new BigDecimal("200.00"), 2, 2020, "1st", "ISBN-A1-" + suffix);
		Book b2 = bookService.create("Book2_" + suffix, authorB, new BigDecimal("300.00"), 2, 2021, "1st", "ISBN-B1-" + suffix);

		AuthorEntity authorAEntity = authorRepository.findByNameIgnoreCase(authorA).orElseThrow();
		List<Book> authorABooks = bookService.findAll(null, "asc", authorAEntity.getId());
		assertEquals(1, authorABooks.size());
		assertEquals(b1.id(), authorABooks.get(0).id());

		String u1 = "user1_" + suffix;
		String u2 = "user2_" + suffix;
		userRepository.save(new UserEntity(u1, passwordEncoder.encode("pass"), "USER"));
		userRepository.save(new UserEntity(u2, passwordEncoder.encode("pass"), "USER"));

		rentalService.rentBook(u1, b1.id(), 3);
		rentalService.rentBook(u2, b2.id(), 4);

		List<RentalResponse> u1Rentals = rentalService.getRentals(u1, null, null, "asc");
		assertEquals(1, u1Rentals.size());
		assertEquals(b1.id(), u1Rentals.get(0).bookId());
		assertEquals(u1, u1Rentals.get(0).borrowedBy());
	}

	@Test
	@Transactional
	void permissionsModelMapsAdminAllPermissionsAndUserGranularPermissions() {
		UserDetails adminDetails = userDetailsService.loadUserByUsername("admin");
		assertTrue(adminDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
		assertTrue(adminDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("BOOK_CREATE")));
		assertTrue(adminDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("BOOK_UPDATE")));
		assertTrue(adminDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("BOOK_DELETE")));
		assertTrue(adminDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("SALES_DASHBOARD_READ")));

		String username = "creator_" + UUID.randomUUID().toString().substring(0, 8);
		UserEntity creator = new UserEntity(username, passwordEncoder.encode("pass"), "USER");
		creator.addPermission(Permission.BOOK_CREATE);
		userRepository.save(creator);

		UserDetails creatorDetails = userDetailsService.loadUserByUsername(username);
		assertTrue(creatorDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
		assertTrue(creatorDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("BOOK_CREATE")));
		assertFalse(creatorDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("SALES_DASHBOARD_READ")));
		assertFalse(creatorDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("BOOK_DELETE")));
	}

	@Test
	@Transactional
	void salesDashboardAggregatesRevenueAndTopBooks() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		String u1 = "sales_u_" + suffix;
		userRepository.save(new UserEntity(u1, passwordEncoder.encode("pass"), "USER"));
		Book book = bookService.create("Sales Book " + suffix, "Sales Author " + suffix, new BigDecimal("400.00"), 3, 2024, "1st", "ISBN-S-" + suffix);

		SalesDashboardResponse before = salesDashboardService.getDashboard();
		rentalService.rentBook(u1, book.id(), 4); // 4 * 20.00 = 80.00 + 5% GST = 84.00
		SalesDashboardResponse after = salesDashboardService.getDashboard();

		assertEquals(0, before.totalRentalRevenue().add(new BigDecimal("84.00")).compareTo(after.totalRentalRevenue()));
		assertEquals(before.totalBooksRented() + 1, after.totalBooksRented());
		assertEquals(before.activeRentals() + 1, after.activeRentals());
		assertNotNull(after.topSellingBooks());
	}

	@Test
	@Transactional
	void cartCheckoutWithUsedDiscountGstAndJasperPdfInvoice() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		String u1 = "buyer_" + suffix;
		userRepository.save(new UserEntity(u1, passwordEncoder.encode("pass"), "USER"));

		Book usedBook = bookService.create(
			"Used Book " + suffix,
			"Author " + suffix,
			new BigDecimal("1000.00"),
			5,
			2023,
			"1st Edition",
			"ISBN-U-" + suffix,
			BookCondition.USED,
			new BigDecimal("20.00"), // 1000 - 20% = 800
			false,
			BigDecimal.ZERO,
			new BigDecimal("5.00"), // 5% GST = 40 -> 840
			new BigDecimal("20.00"),
			true
		);
		assertEquals(0, new BigDecimal("800.00").compareTo(usedBook.effectivePrice()));

		cartService.addItem(u1, usedBook.id(), 2);
		OrderService.OrderResponse order = orderService.checkout(u1);
		assertEquals(0, new BigDecimal("1600.00").compareTo(order.baseAmount()));
		assertEquals(0, new BigDecimal("80.00").compareTo(order.gstAmount()));
		assertEquals(0, new BigDecimal("40.00").compareTo(order.cgstAmount()));
		assertEquals(0, new BigDecimal("40.00").compareTo(order.sgstAmount()));
		assertEquals(0, new BigDecimal("1680.00").compareTo(order.totalAmount()));
		assertEquals(3, bookService.findById(usedBook.id()).orElseThrow().quantity());

		byte[] invoicePdf = reportService.exportOrderInvoicePdf(order.id(), u1, false);
		assertTrue(invoicePdf.length > 100);
		assertEquals("%PDF-", new String(invoicePdf, 0, 5));

		byte[] summaryPdf = reportService.exportSalesSummaryPdf();
		assertTrue(summaryPdf.length > 100);
		assertEquals("%PDF-", new String(summaryPdf, 0, 5));
	}

	@Test
	@Transactional
	void sellRequestApproveAddsUsedBookToInventory() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		String seller = "seller_" + suffix;
		userRepository.save(new UserEntity(seller, passwordEncoder.encode("pass"), "USER"));

		SellRequestService.SellRequestResponse submitted = sellRequestService.submit(
			seller, "Sold Book " + suffix, "Seller Author", "ISBN-SELL-" + suffix, BookCondition.USED, new BigDecimal("400.00")
		);
		assertEquals(SellRequestStatus.PENDING, submitted.status());

		SellRequestService.SellRequestResponse approved = sellRequestService.approve(submitted.id());
		assertEquals(SellRequestStatus.APPROVED, approved.status());
		assertTrue(bookRepository.findByIsbnIgnoreCase("ISBN-SELL-" + suffix).isPresent());
	}

	@Test
	@Transactional
	void clearanceJobFlagsBooksInactiveFor30DaysAndSkipsActiveBooks() {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		Book stale = bookService.create("Stale Book " + suffix, "Author " + suffix, new BigDecimal("500.00"), 2, 2023, "1st", "ISBN-STALE-" + suffix);
		Book active = bookService.create("Active Book " + suffix, "Author " + suffix, new BigDecimal("500.00"), 2, 2023, "1st", "ISBN-ACT-" + suffix);

		var staleEntity = bookRepository.findById(stale.id()).orElseThrow();
		staleEntity.setLastActivityAt(java.time.LocalDateTime.now().minusDays(31));
		bookRepository.save(staleEntity);

		var activeEntity = bookRepository.findById(active.id()).orElseThrow();
		activeEntity.setLastActivityAt(java.time.LocalDateTime.now().minusDays(5));
		bookRepository.save(activeEntity);

		List<Book> flagged = bookService.evaluateClearance(null);
		assertTrue(flagged.stream().anyMatch(b -> b.id().equals(stale.id()) && Boolean.TRUE.equals(b.isClearance())));
		assertFalse(flagged.stream().anyMatch(b -> b.id().equals(active.id())));

		Book updatedStale = bookService.findById(stale.id()).orElseThrow();
		assertEquals(0, new BigDecimal("400.00").compareTo(updatedStale.effectivePrice())); // 500 - 20%
	}

	@Test
	void concurrentRentalsForQuantity3With4UsersAllowsOnly3() throws Exception {
		String suffix = UUID.randomUUID().toString().substring(0, 8);
		List<UserEntity> users = new ArrayList<>();
		for (int i = 1; i <= 4; i++) {
			users.add(userRepository.save(new UserEntity(
				"concurrent_user_" + i + "_" + suffix,
				passwordEncoder.encode("pass"),
				"USER"
			)));
		}

		Book book = bookService.create(
			"Concurrency Book " + suffix,
			"Brian Goetz",
			new BigDecimal("600.00"),
			3,
			2006,
			"1st Edition",
			"ISBN-" + suffix
		);

		List<Long> createdRentalIds = new CopyOnWriteArrayList<>();
		ExecutorService executor = Executors.newFixedThreadPool(4);
		CountDownLatch readyLatch = new CountDownLatch(4);
		CountDownLatch startLatch = new CountDownLatch(1);
		AtomicInteger successCount = new AtomicInteger(0);
		AtomicInteger conflictCount = new AtomicInteger(0);

		try {
			List<Future<?>> futures = new ArrayList<>();
			for (UserEntity user : users) {
				futures.add(executor.submit(() -> {
					readyLatch.countDown();
					startLatch.await();
					try {
						RentalResponse r = rentalService.rentBook(user.getUsername(), book.id(), 3);
						createdRentalIds.add(r.id());
						successCount.incrementAndGet();
					} catch (ResponseStatusException ex) {
						if (ex.getStatusCode().value() == 409) {
							conflictCount.incrementAndGet();
						} else {
							throw ex;
						}
					}
					return null;
				}));
			}

			readyLatch.await();
			startLatch.countDown();
			for (Future<?> f : futures) {
				f.get(15, TimeUnit.SECONDS);
			}

			assertEquals(3, successCount.get());
			assertEquals(1, conflictCount.get());
			assertEquals(0, bookService.findById(book.id()).orElseThrow().quantity());
		} finally {
			executor.shutdownNow();
			rentalRepository.deleteAllById(createdRentalIds);
			bookRepository.deleteById(book.id());
			userRepository.deleteAll(users);
		}
	}
}
