package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.MessageResponse;
import com.example.digitallegacy.entity.Notification;
import com.example.digitallegacy.entity.User;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.UserRepository;
import com.example.digitallegacy.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(notificationService.getNotificationsForUser(user.getId()));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(notificationService.getUnreadNotificationsForUser(user.getId()));
    }

    @PostMapping("/{notificationId}/read")
    public ResponseEntity<MessageResponse> markRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(new MessageResponse("Notification marked as read"));
    }

    @PostMapping("/read-all")
    public ResponseEntity<MessageResponse> markAllRead(Principal principal) {
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok(new MessageResponse("All notifications marked as read"));
    }
}
