package org.roomrental.group.RoomieHub.room;

import org.roomrental.group.RoomieHub.photos.PhotoResponseDTO;
import org.roomrental.group.RoomieHub.amenity.AmenityResponseDTO; // 👈 Make sure this is imported

import java.time.LocalDateTime;
import java.util.List;

public record RoomResponseDTO(
        Long roomId,
        Long ownerId,
        String title,
        String description,
        Double pricePerNight,
        String location,
        Double latitude,
        Double longitude,
        String roomType,
        String status,
        Integer sizeSqft,
        Integer maxOccupancy,
        Boolean hasPrivateBathroom,
        Boolean isFurnished,
        Boolean isVerified,
        Integer totalViews,
        Integer totalBookings,
        Double averageRating,

        // 💻 CHANGE THIS EXACT LINE RIGHT HERE:
        List<AmenityResponseDTO> amenities, // 👈 Rename to amenities and use the DTO type!
        List<PhotoResponseDTO> photos,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
