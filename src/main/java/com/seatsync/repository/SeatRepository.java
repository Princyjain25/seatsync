package com.seatsync.repository;

import com.seatsync.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByEventIdOrderByRowLabelAscSeatNumberAsc(Long eventId);

    List<Seat> findByEventIdAndStatus(Long eventId, Seat.SeatStatus status);

    @Modifying
    @Query("UPDATE Seat s SET s.status = :status WHERE s.id IN :ids AND s.status = :expectedStatus")
    int updateStatusByIdsAndExpectedStatus(
        @Param("ids") List<Long> ids,
        @Param("status") Seat.SeatStatus status,
        @Param("expectedStatus") Seat.SeatStatus expectedStatus
    );
}
