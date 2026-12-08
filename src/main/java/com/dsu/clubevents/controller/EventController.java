package com.dsu.clubevents.controller;

import com.dsu.clubevents.dto.EventRequest;
import com.dsu.clubevents.dto.EventResponse;
import com.dsu.clubevents.dto.SignupRequest;
import com.dsu.clubevents.dto.SignupResponse;
import com.dsu.clubevents.service.EventService;
import com.dsu.clubevents.service.SignupService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final SignupService signupService;

    public EventController(EventService eventService, SignupService signupService) {
        this.eventService = eventService;
        this.signupService = signupService;
    }

    // P1: POST /api/events -> 201 + Location
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request) {
        EventResponse created = eventService.createEvent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // P2: GET /api/events?minSeats= -> 200
    @GetMapping
    public ResponseEntity<List<EventResponse>> listEvents(@RequestParam(required = false) Integer minSeats) {
        return ResponseEntity.ok(eventService.listEvents(minSeats));
    }

    // P3: GET /api/events/{id} -> 200
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    // P4: PUT /api/events/{id} -> 200
    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable Long id,
                                                     @Valid @RequestBody EventRequest request) {
        return ResponseEntity.ok(eventService.updateEvent(id, request));
    }

    // P5: DELETE /api/events/{id} -> 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    // C1: POST /api/events/{id}/signups -> 201 + Location
    @PostMapping("/{id}/signups")
    public ResponseEntity<SignupResponse> createSignup(@PathVariable Long id,
                                                       @Valid @RequestBody SignupRequest request,
                                                       Authentication auth) {
        SignupResponse created = signupService.createSignup(id, request, auth.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/signups/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // C2: GET /api/events/{id}/signups -> 200
    @GetMapping("/{id}/signups")
    public ResponseEntity<List<SignupResponse>> listEventSignups(@PathVariable Long id) {
        return ResponseEntity.ok(signupService.listSignupsForEvent(id));
    }
}