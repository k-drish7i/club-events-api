package com.dsu.clubevents.controller;

import com.dsu.clubevents.dto.SignupRequest;
import com.dsu.clubevents.dto.SignupResponse;
import com.dsu.clubevents.service.SignupService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signups")
public class SignupController {

    private final SignupService signupService;

    public SignupController(SignupService signupService) {
        this.signupService = signupService;
    }

    // C3: GET /api/signups/mine -> 200
    @GetMapping("/mine")
    public ResponseEntity<List<SignupResponse>> listMySignups(Authentication auth) {
        return ResponseEntity.ok(signupService.listMySignups(auth.getName()));
    }

    // C4: GET /api/signups/{id} -> 200
    @GetMapping("/{id}")
    public ResponseEntity<SignupResponse> getSignup(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(signupService.getSignup(id, auth.getName()));
    }

    // C5: PUT /api/signups/{id} -> 200
    @PutMapping("/{id}")
    public ResponseEntity<SignupResponse> updateSignup(@PathVariable Long id,
                                                       @Valid @RequestBody SignupRequest request,
                                                       Authentication auth) {
        return ResponseEntity.ok(signupService.updateSignup(id, request, auth.getName()));
    }

    // C6: DELETE /api/signups/{id} -> 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSignup(@PathVariable Long id, Authentication auth) {
        signupService.deleteSignup(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}