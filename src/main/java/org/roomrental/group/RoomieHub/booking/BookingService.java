package org.roomrental.group.RoomieHub.booking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface BookingService {

    Booking create(Booking booking, Long roomId, Long renterId);

    Booking update(Booking booking, Long id);

    Booking findById(Long id);

    Page<Booking> findAll(Pageable pageable, Authentication authentication);

    void deleteById(Long id);

    Booking approve(Long bookingId, Authentication authentication);

    Booking reject(
            Long bookingId,
            String cancellationReason,
            Authentication authentication
    );

    Booking complete(Long bookingId, Authentication authentication);
}