package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.dto.LoginRequest;
import com.example.digitallegacy.dto.LoginResponse;
import com.example.digitallegacy.dto.RegisterRequest;
import com.example.digitallegacy.dto.UserResponse;
import com.example.digitallegacy.entity.Admin;
import com.example.digitallegacy.entity.User;
import com.example.digitallegacy.exception.BadRequestException;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.AdminRepository;
import com.example.digitallegacy.repository.UserRepository;
import com.example.digitallegacy.security.JwtTokenProvider;
import com.example.digitallegacy.service.AuthService;
import com.example.digitallegacy.service.AuditService;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditService auditService;

    public AuthServiceImpl(UserRepository userRepository,
                           AdminRepository adminRepository,
                           BCryptPasswordEncoder passwordEncoder,
                           JwtTokenProvider tokenProvider,
                           AuditService auditService) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditService = auditService;
    }

    @PostConstruct
    public void init() {
        seedAdmin();
    }

    @Override
    @Transactional
    public void seedAdmin() {
        String adminEmail = "admin@legacy.com";
        Optional<User> adminOpt = userRepository.findByEmail(adminEmail);

        if (adminOpt.isEmpty()) {

            User adminUser = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .role("ROLE_ADMIN")
                    .status("ACTIVE")
                    .lastHeartbeat(LocalDateTime.now())
                    .build();

            userRepository.save(adminUser);

            Admin adminEntity = Admin.builder()
                    .username("admin")
                    .email(adminEmail)
                    .password(adminUser.getPassword())
                    .fullName("System Administrator")
                    .build();

            adminRepository.save(adminEntity);

            auditService.log(
                    "SYSTEM",
                    null,
                    "SEED_ADMIN",
                    "Default admin account seeded successfully",
                    "127.0.0.1"
            );
        }
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request, String ipAddress) {

        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if ("ROLE_NOMINEE".equalsIgnoreCase(existingUser.getRole())) {
                existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
                existingUser.setFullName(request.getFullName());
                existingUser.setPhoneNumber(request.getPhoneNumber());
                existingUser.setDob(request.getDob());
                existingUser.setAddress(request.getAddress());
                existingUser.setHeartbeatInterval(
                        request.getHeartbeatInterval() != null
                                ? request.getHeartbeatInterval()
                                : 180
                );
                existingUser.setGracePeriod(
                        request.getGracePeriod() != null
                                ? request.getGracePeriod()
                                : 30
                );
                existingUser.setLastHeartbeat(LocalDateTime.now());
                existingUser.setStatus("ACTIVE");
                existingUser.setRole("ROLE_USER");

                User savedUser = userRepository.save(existingUser);

                auditService.log(
                        savedUser.getRole(),
                        savedUser.getId(),
                        "REGISTER_NOMINEE_CONVERSION",
                        "Nominee user successfully registered and promoted to ROLE_USER",
                        ipAddress
                );

                return mapToUserResponse(savedUser);
            } else {
                throw new BadRequestException("Email is already in use");
            }
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .dob(request.getDob())
                .address(request.getAddress())
                .heartbeatInterval(
                        request.getHeartbeatInterval() != null
                                ? request.getHeartbeatInterval()
                                : 180
                )
                .gracePeriod(
                        request.getGracePeriod() != null
                                ? request.getGracePeriod()
                                : 30
                )
                .lastHeartbeat(LocalDateTime.now())
                .status("ACTIVE")
                .role(request.getRole())
                .build();

        User savedUser = userRepository.save(user);

        auditService.log(
                savedUser.getRole(),
                savedUser.getId(),
                "REGISTER",
                "User registered successfully",
                ipAddress
        );

        return mapToUserResponse(savedUser);
    }

    @Override
    public LoginResponse login(LoginRequest request, String ipAddress) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        )) {

            throw new BadRequestException(
                    "Invalid email or password"
            );
        }

        String token = tokenProvider.generateToken(
                user.getEmail(),
                user.getRole()
        );

        auditService.log(
                user.getRole(),
                user.getId(),
                "LOGIN",
                "User logged in successfully",
                ipAddress
        );

        return LoginResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .status(user.getStatus())
                .id(user.getId())
                .build();
    }

    @Override
    public UserResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(
            String email,
            RegisterRequest request,
            String ipAddress
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setDob(request.getDob());
        user.setAddress(request.getAddress());

        if (request.getHeartbeatInterval() != null) {
            user.setHeartbeatInterval(
                    request.getHeartbeatInterval()
            );
        }

        if (request.getGracePeriod() != null) {
            user.setGracePeriod(
                    request.getGracePeriod()
            );
        }

        User updatedUser = userRepository.save(user);

        auditService.log(
                updatedUser.getRole(),
                updatedUser.getId(),
                "UPDATE_PROFILE",
                "User updated profile",
                ipAddress
        );

        return mapToUserResponse(updatedUser);
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void simulateHeartbeatTimeShift(
            Long userId,
            int daysBack,
            String ipAddress
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        user.setLastHeartbeat(
                user.getLastHeartbeat()
                        .minusDays(daysBack)
        );

        userRepository.save(user);

        auditService.log(
                "ADMIN",
                userId,
                "SIMULATE_TIME_SHIFT",
                "Simulated time-shifting user last heartbeat by -" +
                        daysBack +
                        " days",
                ipAddress
        );
    }

    private UserResponse mapToUserResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .dob(user.getDob())
                .address(user.getAddress())
                .heartbeatInterval(user.getHeartbeatInterval())
                .gracePeriod(user.getGracePeriod())
                .lastHeartbeat(user.getLastHeartbeat())
                .status(user.getStatus())
                .role(user.getRole())
                .build();
    }
}