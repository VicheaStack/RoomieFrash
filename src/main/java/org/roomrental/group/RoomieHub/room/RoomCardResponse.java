package org.roomrental.group.RoomieHub.room;

public record RoomCardResponse(
        Long roomId,
        String title,
        String location,
        Double pricePerNight,
        String roomType,
        Integer maxOccupancy,
        Boolean hasPrivateBathroom,
        Boolean isFurnished,
        Double averageRating,
        String primaryPhotoUrl
) {}