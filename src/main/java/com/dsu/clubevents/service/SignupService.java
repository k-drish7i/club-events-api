package com.dsu.clubevents.service;

import com.dsu.clubevents.domain.AppUser;
import com.dsu.clubevents.domain.Event;
import com.dsu.clubevents.domain.Signup;
import com.dsu.clubevents.dto.SignupRequest;
import com.dsu.clubevents.dto.SignupResponse;
import com.dsu.clubevents.exception.BadRequestException;
import com.dsu.clubevents.exception.ConflictException;
import com.dsu.clubevents.exception.ForbiddenException;
import com.dsu.clubevents.exception.NotFoundException;
import com.dsu.clubevents.repository.AppUserRepository;
import com.dsu.clubevents.repository.EventRepository;
import com.dsu.clubevents.repository.SignupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SignupService {

    private final SignupRepository signupRepository;
    private final EventRepository eventRepository;
    private final AppUserRepository userRepository;

    public SignupService(SignupRepository signupRepository,
                         EventRepository eventRepository,
                         AppUserRepository userRepository) {
        this.signupRepository = signupRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    private AppUser getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("user '" + username + "' not found"));
    }

    // C1: POST /api/events/{eventId}/signups (Logged-in user -> becomes owner)
    // Order of checks (Professor feedback #3): 400 (@Valid) -> 404 -> Rule B (400) -> Rule A (409)
    @Transactional
    public SignupResponse createSignup(Long eventId, SignupRequest request, String username) {
        // 1. 404 check: does the event exist?
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("event " + eventId + " not found"));

        AppUser owner = getCurrentUser(username);

        // 2. Rule B (400): 1 + guests cannot exceed remaining seats
        int seatsUsed = signupRepository.countSeatsUsedByEventId(eventId);
        int freeSeats = event.getMaxSeats() - seatsUsed;
        int requestedSeats = 1 + request.guests();
        if (requestedSeats > freeSeats) {
            throw new BadRequestException("guests must be 0 to 3 and within remaining event seats");
        }

        // 3. Rule A (409): same person cannot sign up twice for the same event
        if (signupRepository.existsByEventIdAndOwnerId(eventId, owner.getId())) {
            throw new ConflictException("you have already signed up for event " + eventId);
        }

        String cleanNote = (request.note() == null || request.note().isBlank()) ? null : request.note().trim();
        Signup signup = new Signup(event, owner, LocalDateTime.now(), request.guests(), cleanNote);
        Signup saved = signupRepository.save(signup);

        return SignupResponse.from(saved);
    }

    // C2: GET /api/events/{eventId}/signups (Anyone)
    @Transactional(readOnly = true)
    public List<SignupResponse> listSignupsForEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new NotFoundException("event " + eventId + " not found");
        }
        return signupRepository.findByEventIdWithDetails(eventId).stream()
                .map(SignupResponse::from)
                .toList();
    }

    // C3: GET /api/signups/mine (Logged-in user -> own signups)
    @Transactional(readOnly = true)
    public List<SignupResponse> listMySignups(String username) {
        AppUser owner = getCurrentUser(username);
        return signupRepository.findByOwnerIdWithDetails(owner.getId()).stream()
                .map(SignupResponse::from)
                .toList();
    }

    // C4: GET /api/signups/{id} (Owner or Admin)
    @Transactional(readOnly = true)
    public SignupResponse getSignup(Long id, String username) {
        Signup signup = signupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NotFoundException("signup " + id + " not found"));

        AppUser caller = getCurrentUser(username);
        boolean isOwner = signup.getOwner().getId().equals(caller.getId());
        boolean isAdmin = "ADMIN".equals(caller.getRole());

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("you can only view your own signup");
        }

        return SignupResponse.from(signup);
    }

    // C5: PUT /api/signups/{id} (Owner only -> Rule C = 403)
    @Transactional
    public SignupResponse updateSignup(Long id, SignupRequest request, String username) {
        // 1. 404 check
        Signup signup = signupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NotFoundException("signup " + id + " not found"));

        AppUser caller = getCurrentUser(username);

        // 2. Rule C (403): owner only
        if (!signup.getOwner().getId().equals(caller.getId())) {
            throw new ForbiddenException("only the owner may modify this signup");
        }

        // 3. Rule B (400): exclude this signup's own old seats (Professor feedback #1!)
        Event event = signup.getEvent();
        int seatsUsedByOthers = signupRepository.countSeatsUsedByEventIdExcluding(event.getId(), signup.getId());
        int freeSeats = event.getMaxSeats() - seatsUsedByOthers;
        int requestedSeats = 1 + request.guests();
        if (requestedSeats > freeSeats) {
            throw new BadRequestException("guests must be 0 to 3 and within remaining event seats");
        }

        signup.setGuests(request.guests());
        signup.setNote((request.note() == null || request.note().isBlank()) ? null : request.note().trim());
        Signup saved = signupRepository.save(signup);

        return SignupResponse.from(saved);
    }

    // C6: DELETE /api/signups/{id} (Owner or Admin)
    @Transactional
    public void deleteSignup(Long id, String username) {
        Signup signup = signupRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NotFoundException("signup " + id + " not found"));

        AppUser caller = getCurrentUser(username);
        boolean isOwner = signup.getOwner().getId().equals(caller.getId());
        boolean isAdmin = "ADMIN".equals(caller.getRole());

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("you can only delete your own signup");
        }

        signupRepository.delete(signup);
    }
}