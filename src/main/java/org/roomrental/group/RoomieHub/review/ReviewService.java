package org.roomrental.group.RoomieHub.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

public interface ReviewService {
    Review create(Review review, Long renterId, Long roomId, Long bookingId);
    Review update(Review review, Long id);
    Page<Review> findByRoom(Long roomId, Pageable pageable);
    Review findById(Long id);
    Page<Review> findAll(Pageable pageable);
    void deleteById(Long id);
    Review addOwnerResponse(Long reviewId, String ownerResponse);
}