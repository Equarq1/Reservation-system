package com.edmin.reservation_system.reservations.availability;

import com.edmin.reservation_system.reservations.ReservationRepository;
import com.edmin.reservation_system.reservations.ReservationStatus;
import com.edmin.reservation_system.rooms.RoomEntity;
import com.edmin.reservation_system.rooms.RoomRepository;
import com.edmin.reservation_system.rooms.RoomStatus;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {

    private final Logger log = LoggerFactory.getLogger(ReservationAvailabilityService.class);
    private final ReservationRepository repository;

    private final List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.APPROVED,
            ReservationStatus.PENDING
    );


    private final RoomRepository roomRepository;

    public ReservationAvailabilityService(ReservationRepository repository, RoomRepository roomRepository) {
        this.repository = repository;
        this.roomRepository = roomRepository;
    }

    public boolean isReservationAvailable(Long roomId, LocalDate startDate, LocalDate endDate) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("start date must be 1 day earlier than end date");
        }

        RoomEntity room = roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with id = " + roomId));
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            return false;
        }

        List<Long> conflictingIds = repository.findConflictReservationIds(roomId, startDate, endDate, activeStatuses);
        if (conflictingIds.isEmpty()) {
            return true;
        }
        log.info("Conflict with ids = {}", conflictingIds);
        return false;
    }

    public boolean isReservationAvailableForUpdate(Long roomId, LocalDate startDate, LocalDate endDate, Long excludeReservationId) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("start date must be at least 1 day earlier than end date");
        }

        List<Long> conflictingIds = repository.findConflictReservationIds(
                roomId, startDate, endDate, activeStatuses);

        boolean hasConflicts = conflictingIds.stream()
                .anyMatch(id -> !id.equals(excludeReservationId));

        return !hasConflicts;
    }
}
