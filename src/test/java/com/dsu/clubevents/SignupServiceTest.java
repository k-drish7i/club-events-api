package com.dsu.clubevents;

import com.dsu.clubevents.domain.AppUser;
import com.dsu.clubevents.domain.Event;
import com.dsu.clubevents.dto.SignupRequest;
import com.dsu.clubevents.dto.SignupResponse;
import com.dsu.clubevents.exception.BadRequestException;
import com.dsu.clubevents.exception.ConflictException;
import com.dsu.clubevents.exception.ForbiddenException;
import com.dsu.clubevents.repository.AppUserRepository;
import com.dsu.clubevents.repository.EventRepository;
import com.dsu.clubevents.repository.SignupRepository;
import com.dsu.clubevents.service.EventService;
import com.dsu.clubevents.service.SignupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class SignupServiceTest {

    @Autowired private SignupService signupService;
    @Autowired private EventService eventService;
    @Autowired private AppUserRepository userRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private SignupRepository signupRepository;

    private AppUser mina;
    private AppUser omar;
    private Event smallEvent;

    @BeforeEach
    void setUp() {
        signupRepository.deleteAllInBatch();
        eventRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        mina = userRepository.saveAndFlush(new AppUser("mina", "hash", "USER"));
        omar = userRepository.saveAndFlush(new AppUser("omar", "hash", "USER"));
        smallEvent = eventRepository.saveAndFlush(new Event("Coffee Mixer", "Lounge", 3, LocalDate.of(2026, 12, 20)));
    }

    @Test
    void createSignup_success() {
        SignupResponse res = signupService.createSignup(smallEvent.getId(), new SignupRequest(1, "Hi"), "mina");
        assertNotNull(res.id());
        assertEquals("mina", res.ownerUsername());
        assertEquals(1, res.guests());
    }

    @Test
    void createSignup_ruleA_duplicateUserThrowsConflict409() {
        signupService.createSignup(smallEvent.getId(), new SignupRequest(0, "First"), "mina");
        assertThrows(ConflictException.class, () ->
                signupService.createSignup(smallEvent.getId(), new SignupRequest(0, "Second"), "mina")
        );
    }

    @Test
    void createSignup_ruleB_exceedsSeatsThrowsBadRequest400() {
        signupService.createSignup(smallEvent.getId(), new SignupRequest(2, "Full"), "mina");
        assertThrows(BadRequestException.class, () ->
                signupService.createSignup(smallEvent.getId(), new SignupRequest(0, "No room"), "omar")
        );
    }

    @Test
    void updateSignup_ruleC_nonOwnerThrowsForbidden403() {
        SignupResponse created = signupService.createSignup(smallEvent.getId(), new SignupRequest(1, "Mine"), "mina");
        assertThrows(ForbiddenException.class, () ->
                signupService.updateSignup(created.id(), new SignupRequest(0, "Hack"), "omar")
        );
    }

    @Test
    void updateSignup_ownerCanKeepSameGuestsOnFullEvent() {
        SignupResponse created = signupService.createSignup(smallEvent.getId(), new SignupRequest(2, "Full"), "mina");
        SignupResponse updated = signupService.updateSignup(created.id(), new SignupRequest(2, "Updated note"), "mina");
        assertEquals("Updated note", updated.note());
        assertEquals(2, updated.guests());
    }

    @Test
    void deleteEvent_withSignupsThrowsConflict409() {
        signupService.createSignup(smallEvent.getId(), new SignupRequest(0, "Active"), "mina");
        assertThrows(ConflictException.class, () ->
                eventService.deleteEvent(smallEvent.getId())
        );
    }
}