package com.dsu.clubevents.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotNull(message = "guests is required")
        @Min(value = 0, message = "guests must be between 0 and 3")
        @Max(value = 3, message = "guests must be between 0 and 3")
        Integer guests,

        @Size(max = 255, message = "note must be at most 255 characters")
        String note
) {
}