package org.roomrental.group.RoomieHub.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.room.roomId = :roomId")
    boolean existsActiveBookingByRoomId(@Param("roomId") Long roomId);

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.roomId = :roomId
          AND b.status <> 'CANCELLED'
          AND b.startDate < :endDate
          AND b.endDate > :startDate
        """)
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
