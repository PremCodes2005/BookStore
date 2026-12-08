package com.example.bookstore_api.author;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuthorRepository extends JpaRepository<AuthorEntity, Long> {
    Optional<AuthorEntity> findByNameIgnoreCase(String name);
    List<AuthorEntity> findAllByOrderByNameAsc();
}
