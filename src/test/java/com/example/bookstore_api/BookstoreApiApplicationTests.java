package com.example.bookstore_api;

import com.example.bookstore_api.book.Book;
import com.example.bookstore_api.book.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookstoreApiApplicationTests {

	@Autowired
	private BookService bookService;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void createBookWithSameTitleUpdatesQuantityWithoutNewId() {
		Book first = bookService.create("Effective Java", "Joshua Bloch", new BigDecimal("550.00"), 3, 2018);
		Book second = bookService.create("effective java", "Joshua Bloch", new BigDecimal("550.00"), 2, 2018);

		assertEquals(first.id(), second.id());
		assertEquals(first.quantity() + 2, second.quantity());
		assertEquals(2018, second.publishedYear());
	}

}
