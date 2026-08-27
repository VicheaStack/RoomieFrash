package org.roomrental.group.RoomieHub.photos;

public record PhotoResponseDTO(
        Long photoId,
        String photoUrl,
        String caption,
        Boolean isPrimary,
        Integer displayOrder
) {
}