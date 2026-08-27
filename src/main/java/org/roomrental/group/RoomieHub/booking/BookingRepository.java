package org.roomrental.group.RoomieHub.booking;

import org.roomrental.group.RoomieHub.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // OWNER
    @EntityGraph(attributePaths = {
            "room",
            "room.owner",
            "renter",
            "review",
            "payment"
    })
    Page<Booking> findByRoom_Owner(User owner, Pageable pageable);

    // RENTER (the one your frontend uses)
    @EntityGraph(attributePaths = {
            "room",
            "room.owner",
            "renter",
            "review",
            "payment"
    })
    Page<Booking> findByRenter(User renter, Pageable pageable);

    // ALL
    @EntityGraph(attributePaths = {
            "room",
            "room.owner",
            "renter",
            "review",
            "payment"
    })
    @Query("SELECT DISTINCT b FROM Booking b")
    Page<Booking> findAllWithRelations(Pageable pageable);

    @EntityGraph(attributePaths = {
            "room",
            "room.owner",
            "renter",
            "review",
            "payment"
    })
    @Override
    Optional<Booking> findById(Long id);

    // Other methods
    List<Booking> findByRoom_RoomId(Long roomId);

    void deleteByRoom_RoomId(Long roomId);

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