package org.roomrental.group.RoomieHub.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReviewRequestDTO(

        @NotNull
        Long roomId,

        @NotNull
        Long renterId,

        @NotNull
        Long bookingId,

        @NotNull
        @Min(1)
        @Max(5)
        Integer rating,

        String title,

        @NotBlank
        String comment
) {
}