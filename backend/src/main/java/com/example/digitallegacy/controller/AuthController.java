package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.*;
import com.example.digitallegacy.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(authService.register(request, ip));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(authService.login(request, ip));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(Principal principal) {
        return ResponseEntity.ok(authService.getProfile(principal.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody RegisterRequest request, Principal principal, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(authService.updateProfile(principal.getName(), request, ip));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @PostMapping("/users/{userId}/simulate-shift")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<MessageResponse> simulateTimeShift(
            @PathVariable Long userId,
            @RequestParam int daysBack,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        authService.simulateHeartbeatTimeShift(userId, daysBack, ip);
        return ResponseEntity.ok(new MessageResponse("Heartbeat shifted back by " + daysBack + " days."));
    }
}
