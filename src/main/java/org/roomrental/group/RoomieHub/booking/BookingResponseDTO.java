package org.roomrental.group.RoomieHub.booking;

import org.roomrental.group.RoomieHub.user.UserResponseDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponseDTO(
        Long bookingId,
        Long roomId,

        // Renter
        Long renterId,
        UserResponseDTO tenant,

        // Owner
        UserResponseDTO owner,

        LocalDate startDate,
        LocalDate endDate,
        Integer totalNights,
        Double pricePerNight,
        Double totalAmount,
        String status,
        String specialRequests,
        String cancellationReason,
        LocalDateTime cancelledAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long paymentId,
        Long reviewId
) {
}