package org.roomrental.group.RoomieHub.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {
            "renter",
            "room",
            "room.owner",
            "booking"
    })
    Page<Review> findByRoom_RoomId(Long roomId, Pageable pageable);

    @EntityGraph(attributePaths = {
            "renter",
            "room",
            "room.owner",
            "booking"
    })
    @Override
    Optional<Review> findById(Long id);

    @EntityGraph(attributePaths = {
            "renter",
            "room",
            "room.owner",
            "booking"
    })
    @Override
    Page<Review> findAll(Pageable pageable);

    boolean existsByBookingBookingId(Long bookingId);

    Optional<Review> findByBookingBookingId(Long bookingId);

    void deleteByRoom_RoomId(Long roomId);

    boolean existsByRenterUserIdAndRoomRoomId(Long renterId, Long roomId);
}