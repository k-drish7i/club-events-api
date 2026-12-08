package com.dsu.clubevents.controller;

import com.dsu.clubevents.domain.AppUser;
import com.dsu.clubevents.dto.AuthResponse;
import com.dsu.clubevents.dto.LoginRequest;
import com.dsu.clubevents.dto.SignupAuthRequest;
import com.dsu.clubevents.exception.ConflictException;
import com.dsu.clubevents.repository.AppUserRepository;
import com.dsu.clubevents.security.JwtTokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthController(AppUserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    // A1: POST /api/auth/signup
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupAuthRequest request) {
        String cleanUsername = request.username().trim();
        if (userRepository.existsByUsername(cleanUsername)) {
            throw new ConflictException("username '" + cleanUsername + "' is already taken");
        }

        AppUser user = new AppUser(
                cleanUsername,
                passwordEncoder.encode(request.password()),
                "USER"
        );
        AppUser saved = userRepository.save(user);
        String token = jwtTokenService.generateToken(saved);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(saved.getId(), saved.getUsername(), saved.getRole(), token));
    }

    // A2: POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new BadCredentialsException("invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("invalid username or password");
        }

        String token = jwtTokenService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(user.getId(), user.getUsername(), user.getRole(), token));
    }
}