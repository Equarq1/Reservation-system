package com.edmin.reservation_system.reservations;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long>, JpaSpecificationExecutor<ReservationEntity> {

    @Query("SELECT r.id from ReservationEntity r WHERE r.room.id = :roomId" +
            " AND :startDate < r.endDate" +
            " AND r.startDate < :endDate" +
            " AND r.status in :statuses")
    List<Long> findConflictReservationIds(@Param("roomId") Long roomId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          @Param("statuses") List<ReservationStatus> statuses);

}