package com.dsu.clubevents.dto;

import com.dsu.clubevents.domain.Event;
import java.time.LocalDate;

public record EventResponse(
        Long id,
        String title,
        String location,
        int maxSeats,
        int seatsTaken,
        int seatsRemaining,
        LocalDate eventDate
) {
    public static EventResponse from(Event event, int seatsTaken) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getLocation(),
                event.getMaxSeats(),
                seatsTaken,
                Math.max(0, event.getMaxSeats() - seatsTaken),
                event.getEventDate()
        );
    }
}