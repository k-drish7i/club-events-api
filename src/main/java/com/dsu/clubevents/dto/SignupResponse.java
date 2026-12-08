package com.dsu.clubevents.dto;

import com.dsu.clubevents.domain.Signup;
import java.time.LocalDateTime;

public record SignupResponse(
        Long id,
        Long eventId,
        String eventTitle,
        Long ownerId,
        String ownerUsername,
        LocalDateTime createdAt,
        int guests,
        String note
) {
    public static SignupResponse from(Signup signup) {
        return new SignupResponse(
                signup.getId(),
                signup.getEvent().getId(),
                signup.getEvent().getTitle(),
                signup.getOwner().getId(),
                signup.getOwner().getUsername(),
                signup.getCreatedAt(),
                signup.getGuests(),
                signup.getNote()
        );
    }
}