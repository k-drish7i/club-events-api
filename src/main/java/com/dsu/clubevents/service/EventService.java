package com.dsu.clubevents.service;

import com.dsu.clubevents.domain.Event;
import com.dsu.clubevents.dto.EventRequest;
import com.dsu.clubevents.dto.EventResponse;
import com.dsu.clubevents.exception.BadRequestException;
import com.dsu.clubevents.exception.ConflictException;
import com.dsu.clubevents.exception.NotFoundException;
import com.dsu.clubevents.repository.EventRepository;
import com.dsu.clubevents.repository.SignupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final SignupRepository signupRepository;

    public EventService(EventRepository eventRepository, SignupRepository signupRepository) {
        this.eventRepository = eventRepository;
        this.signupRepository = signupRepository;
    }

    // P1: POST /api/events (Admin)
    @Transactional
    public EventResponse createEvent(EventRequest request) {
        Event event = new Event(
                request.title().trim(),
                request.location().trim(),
                request.maxSeats(),
                request.eventDate()
        );
        Event saved = eventRepository.save(event);
        return EventResponse.from(saved, 0);
    }

    // P2: GET /api/events?minSeats= (Anyone)
    @Transactional(readOnly = true)
    public List<EventResponse> listEvents(Integer minSeats) {
        List<Event> events;
        if (minSeats != null) {
            if (minSeats < 1) {
                throw new BadRequestException("minSeats must be at least 1");
            }
            events = eventRepository.findByMaxSeatsGreaterThanEqual(minSeats);
        } else {
            events = eventRepository.findAll();
        }

        return events.stream()
                .map(e -> EventResponse.from(e, signupRepository.countSeatsUsedByEventId(e.getId())))
                .toList();
    }

    // P3: GET /api/events/{id} (Anyone)
    @Transactional(readOnly = true)
    public EventResponse getEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("event " + id + " not found"));
        int taken = signupRepository.countSeatsUsedByEventId(id);
        return EventResponse.from(event, taken);
    }

    // P4: PUT /api/events/{id} (Admin)
    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("event " + id + " not found"));

        event.setTitle(request.title().trim());
        event.setLocation(request.location().trim());
        event.setMaxSeats(request.maxSeats());
        event.setEventDate(request.eventDate());

        Event saved = eventRepository.save(event);
        int taken = signupRepository.countSeatsUsedByEventId(id);
        return EventResponse.from(saved, taken);
    }

    // P5: DELETE /api/events/{id} (Admin)
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("event " + id + " not found"));

        if (signupRepository.existsByEventId(id)) {
            throw new ConflictException("cannot delete event " + id + " because it still has signups");
        }

        eventRepository.delete(event);
    }
}