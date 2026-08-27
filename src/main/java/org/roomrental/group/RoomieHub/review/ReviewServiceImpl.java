package org.roomrental.group.RoomieHub.review;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.roomrental.group.RoomieHub.booking.Booking;
import org.roomrental.group.RoomieHub.booking.BookingRepository;
import org.roomrental.group.RoomieHub.room.Room;
import org.roomrental.group.RoomieHub.room.RoomRepository;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Review create(Review review, Long renterId, Long roomId, Long bookingId) {
        // 1. Fetch parent relationships
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found with ID: " + bookingId));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found with ID: " + roomId));

        User renter = userRepository.findById(renterId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + renterId));

        // 2. Map direct relationships to the Review (Owning Side)
        review.setRoom(room);
        review.setRenter(renter);

        // 3. Connect Review and Booking using the synchronization helper method
        // This links both directions in memory perfectly before Hibernate flushes.
        booking.setReview(review);

        // 4. Save via the Parent (Booking) because CascadeType.ALL is configured.
        // Saving the booking will automatically persist the child Review.
        Booking savedBooking = bookingRepository.save(booking);

        return savedBooking.getReview();
    }

    @Override
    @Transactional
    public Review update(Review reviewDetails, Long id) {
        Review existingReview = findById(id);

        // Update fields that are allowed to change
        existingReview.setRating(reviewDetails.getRating());
        existingReview.setTitle(reviewDetails.getTitle());
        existingReview.setComment(reviewDetails.getComment());
        existingReview.setIsFlagged(reviewDetails.getIsFlagged());
        existingReview.setFlagReason(reviewDetails.getFlagReason());
        existingReview.setOwnerResponse(reviewDetails.getOwnerResponse());

        return reviewRepository.save(existingReview);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Review> findByRoom(Long roomId, Pageable pageable) {
        return reviewRepository.findByRoom_RoomId(roomId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Review findById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Review not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Review> findAll(Pageable pageable) {
        return reviewRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Review review = findById(id);

        // Break the relationship with Booking before deleting so Hibernate does not block it
        if (review.getBooking() != null) {
            review.getBooking().setReview(null);
        }

        reviewRepository.delete(review);
    }

    @Override
    @Transactional
    public Review addOwnerResponse(Long reviewId, String ownerResponse) {
        Review review = findById(reviewId);

        if (ownerResponse == null || ownerResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner response cannot be empty");
        }

        review.setOwnerResponse(ownerResponse.trim());
        return reviewRepository.save(review);
    }
}
