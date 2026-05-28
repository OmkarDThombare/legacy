package com.example.digitallegacy.service;

import com.example.digitallegacy.dto.LoginRequest;
import com.example.digitallegacy.dto.LoginResponse;
import com.example.digitallegacy.dto.RegisterRequest;
import com.example.digitallegacy.dto.UserResponse;
import java.util.List;

public interface AuthService {
    UserResponse register(RegisterRequest request, String ipAddress);
    LoginResponse login(LoginRequest request, String ipAddress);
    UserResponse getProfile(String email);
    UserResponse updateProfile(String email, RegisterRequest request, String ipAddress);
    List<UserResponse> getAllUsers();
    void seedAdmin();
    // Helper to simulate heartbeat changes for testing
    void simulateHeartbeatTimeShift(Long userId, int daysBack, String ipAddress);
}
