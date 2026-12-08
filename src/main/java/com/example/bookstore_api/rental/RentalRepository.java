package com.example.bookstore_api.rental;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRepository extends JpaRepository<RentalEntity, Long> {
    List<RentalEntity> findByStatusIgnoreCase(String status, Sort sort);
    List<RentalEntity> findByUser_UsernameIgnoreCase(String username, Sort sort);
    List<RentalEntity> findByUser_UsernameIgnoreCaseAndStatusIgnoreCase(String username, String status, Sort sort);
}
