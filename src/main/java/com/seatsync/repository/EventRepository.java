package com.seatsync.repository;

import com.seatsync.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query(value = "SELECT * FROM events e WHERE " +
           "(CAST(:city AS TEXT) IS NULL OR e.city = :city) AND " +
           "(CAST(:category AS TEXT) IS NULL OR e.category = :category) AND " +
           "(CAST(:fromDate AS TIMESTAMP) IS NULL OR e.event_date >= :fromDate) AND " +
           "(CAST(:toDate AS TIMESTAMP) IS NULL OR e.event_date <= :toDate) AND " +
           "(CAST(:keyword AS TEXT) IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')))",
           countQuery = "SELECT COUNT(*) FROM events e WHERE " +
           "(CAST(:city AS TEXT) IS NULL OR e.city = :city) AND " +
           "(CAST(:category AS TEXT) IS NULL OR e.category = :category) AND " +
           "(CAST(:fromDate AS TIMESTAMP) IS NULL OR e.event_date >= :fromDate) AND " +
           "(CAST(:toDate AS TIMESTAMP) IS NULL OR e.event_date <= :toDate) AND " +
           "(CAST(:keyword AS TEXT) IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')))",
           nativeQuery = true)
    Page<Event> searchEvents(
        @Param("city") String city,
        @Param("category") String category,
        @Param("fromDate") LocalDateTime from,
        @Param("toDate") LocalDateTime to,
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
