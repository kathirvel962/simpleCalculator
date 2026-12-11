package com.calculator.repository;

import com.calculator.entity.Calculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for managing Calculation records in MySQL.
 */
@Repository
public interface CalculationRepository extends JpaRepository<Calculation, Long> {

    /**
     * Returns all calculations ordered from most recent to oldest.
     */
    List<Calculation> findAllByOrderByCreatedAtDescIdDesc();
}
