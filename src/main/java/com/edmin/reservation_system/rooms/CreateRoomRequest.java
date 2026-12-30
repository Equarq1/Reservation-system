package com.edmin.reservation_system.rooms;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(
        @NotBlank
        @Size(max = 30)
        String name,

        @NotNull
        RoomType type,

        @NotNull
        @Min(1)
        Long capacity,

        @NotNull
        RoomStatus status
) {
}
