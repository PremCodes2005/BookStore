package com.example.bookstore_api.book;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
    Optional<BookEntity> findByIsbnIgnoreCase(String isbn);

    Optional<BookEntity> findByTitleIgnoreCaseAndAuthor_NameIgnoreCaseAndEditionIgnoreCase(
        String title,
        String authorName,
        String edition
    );

    Optional<BookEntity> findByTitleIgnoreCaseAndAuthor_NameIgnoreCaseAndEditionIsNull(
        String title,
        String authorName
    );

    List<BookEntity> findByAuthor_Id(Long authorId, Sort sort);

    @Query("SELECT DISTINCT b.publishedYear FROM BookEntity b WHERE b.publishedYear IS NOT NULL ORDER BY b.publishedYear DESC")
    List<Integer> findDistinctPublishedYears();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BookEntity b WHERE b.id = :id")
    Optional<BookEntity> findByIdForUpdate(@Param("id") Long id);

    long countByIsClearanceTrue();
}