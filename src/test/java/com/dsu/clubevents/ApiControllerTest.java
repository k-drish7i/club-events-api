package com.dsu.clubevents;

import com.dsu.clubevents.domain.AppUser;
import com.dsu.clubevents.domain.Event;
import com.dsu.clubevents.domain.Signup;
import com.dsu.clubevents.repository.AppUserRepository;
import com.dsu.clubevents.repository.EventRepository;
import com.dsu.clubevents.repository.SignupRepository;
import com.dsu.clubevents.security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ApiControllerTest {

    @Autowired private WebApplicationContext context;
    @Autowired private AppUserRepository userRepository;
    @Autowired private EventRepository eventRepository;
    @Autowired private SignupRepository signupRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtTokenService jwtTokenService;

    private MockMvc mockMvc;
    private String adminToken;
    private String minaToken;
    private String omarToken;
    private Event fullEvent;
    private Signup minaSignup;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        signupRepository.deleteAllInBatch();
        eventRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();

        AppUser admin = userRepository.saveAndFlush(new AppUser("admin", passwordEncoder.encode("password123"), "ADMIN"));
        AppUser mina = userRepository.saveAndFlush(new AppUser("mina", passwordEncoder.encode("password123"), "USER"));
        AppUser omar = userRepository.saveAndFlush(new AppUser("omar", passwordEncoder.encode("password123"), "USER"));

        adminToken = jwtTokenService.generateToken(admin);
        minaToken = jwtTokenService.generateToken(mina);
        omarToken = jwtTokenService.generateToken(omar);

        fullEvent = eventRepository.saveAndFlush(new Event("Coffee Mixer", "Lounge", 3, LocalDate.of(2026, 12, 20)));
        minaSignup = signupRepository.saveAndFlush(new Signup(fullEvent, mina, LocalDateTime.now(), 2, "Initial"));
    }

    @Test
    void createEvent_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hackathon\",\"location\":\"Room 1\",\"maxSeats\":20,\"eventDate\":\"2026-12-25\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void createEvent_ruleD_userRole_returns403() throws Exception {
        mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + minaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hackathon\",\"location\":\"Room 1\",\"maxSeats\":20,\"eventDate\":\"2026-12-25\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void createEvent_adminSuccess_returns201() throws Exception {
        mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hackathon\",\"location\":\"Room 1\",\"maxSeats\":20,\"eventDate\":\"2026-12-25\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Hackathon"));
    }

    @Test
    void createSignup_validationFails_guestsTooHigh_returns400() throws Exception {
        mockMvc.perform(post("/api/events/" + fullEvent.getId() + "/signups")
                        .header("Authorization", "Bearer " + omarToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guests\":5,\"note\":\"Too many\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createSignup_ruleB_capacityFull_returns400() throws Exception {
        mockMvc.perform(post("/api/events/" + fullEvent.getId() + "/signups")
                        .header("Authorization", "Bearer " + omarToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guests\":0,\"note\":\"No space\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createSignup_ruleA_duplicateSignup_returns409() throws Exception {
        // Use an event that still has free seats so Rule B passes and Rule A triggers 409
        Event openEvent = eventRepository.saveAndFlush(new Event("Open Workshop", "Room 101", 10, LocalDate.of(2026, 12, 22)));
        AppUser mina = userRepository.findByUsername("mina").orElseThrow();
        signupRepository.saveAndFlush(new Signup(openEvent, mina, LocalDateTime.now(), 0, "First signup"));

        mockMvc.perform(post("/api/events/" + openEvent.getId() + "/signups")
                        .header("Authorization", "Bearer " + minaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guests\":0,\"note\":\"Duplicate\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateSignup_ruleC_notOwner_returns403() throws Exception {
        mockMvc.perform(put("/api/signups/" + minaSignup.getId())
                        .header("Authorization", "Bearer " + omarToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guests\":1,\"note\":\"Steal\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void deleteEvent_withSignups_returns409() throws Exception {
        mockMvc.perform(delete("/api/events/" + fullEvent.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}