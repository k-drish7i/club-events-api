package com.dsu.clubevents.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record EventRequest(
        @NotBlank(message = "title is required")
        @Size(max = 150, message = "title must be at most 150 characters")
        String title,

        @NotBlank(message = "location is required")
        @Size(max = 150, message = "location must be at most 150 characters")
        String location,

        @NotNull(message = "maxSeats is required")
        @Min(value = 1, message = "maxSeats must be at least 1")
        Integer maxSeats,

        @NotNull(message = "eventDate is required")
        LocalDate eventDate
) {
}