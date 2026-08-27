package org.roomrental.group.RoomieHub.review;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {org.roomrental.group.RoomieHub.user.UserMapper.class}
)
public interface ReviewMapper {

    @Mapping(source = "room.roomId", target = "roomId")
    @Mapping(source = "renter.userId", target = "renterId")
    @Mapping(source = "booking.bookingId", target = "bookingId")

    // Profiles
    @Mapping(source = "renter", target = "renter")
    @Mapping(source = "room.owner", target = "owner")

    ReviewResponseDTO toDTO(Review review);

    @Mapping(target = "booking", ignore = true)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "renter", ignore = true)
    Review toEntity(ReviewRequestDTO reviewRequestDTO);
}