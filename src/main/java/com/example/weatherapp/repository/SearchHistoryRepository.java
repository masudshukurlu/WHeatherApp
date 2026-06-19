package com.example.weatherapp.repository;

import com.example.weatherapp.model.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link SearchHistory}.
 */
@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    /**
     * Returns all searches ordered by most recent first.
     */
    List<SearchHistory> findAllByOrderBySearchedAtDesc();
}
