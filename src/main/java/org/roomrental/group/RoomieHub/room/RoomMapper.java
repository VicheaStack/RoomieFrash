package org.roomrental.group.RoomieHub.room;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.roomrental.group.RoomieHub.amenity.Amenity;
import org.roomrental.group.RoomieHub.amenity.AmenityResponseDTO;
import org.roomrental.group.RoomieHub.photos.Photo;
import org.roomrental.group.RoomieHub.photos.PhotoResponseDTO;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(source = "owner.userId", target = "ownerId")
    RoomResponseDTO toDTO(Room room);

    PhotoResponseDTO photoToDTO(Photo photo);

    AmenityResponseDTO amenityToDTO(Amenity amenity);

    @Mapping(target = "roomId", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "photos", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "status", ignore = true)          // set default in service
    @Mapping(target = "amenities", ignore = true)
    @Mapping(target = "totalViews", ignore = true)
    @Mapping(target = "totalBookings", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Room toEntity(RoomRequestDTO dto);
}