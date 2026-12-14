package com.example.bookstore_api.book;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClearanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(ClearanceScheduler.class);

    private final BookService bookService;

    public ClearanceScheduler(BookService bookService) {
        this.bookService = bookService;
    }

    @Scheduled(
        cron = "${bookstore.clearance.cron:0 0 2 * * *}",
        zone = "${bookstore.clearance.zone:Asia/Kolkata}"
    )
    public void runClearanceEvaluation() {
        try {
            List<Book> flagged = bookService.evaluateClearance(null);
            log.info("Scheduled clearance job completed. Flagged {} inactive books for clearance.", flagged.size());
        } catch (Exception ex) {
            log.error("Scheduled clearance job failed", ex);
        }
    }
}
