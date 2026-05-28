package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.MessageResponse;
import com.example.digitallegacy.entity.HeartbeatLog;
import com.example.digitallegacy.service.HeartbeatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/heartbeat")
public class HeartbeatController {

    private final HeartbeatService heartbeatService;

    public HeartbeatController(HeartbeatService heartbeatService) {
        this.heartbeatService = heartbeatService;
    }

    @PostMapping("/trigger")
    public ResponseEntity<MessageResponse> triggerHeartbeat(Principal principal, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        heartbeatService.triggerHeartbeat(principal.getName(), ip);
        return ResponseEntity.ok(new MessageResponse("Heartbeat received. Account status set to ACTIVE."));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<HeartbeatLog>> getLogs(Principal principal) {
        return ResponseEntity.ok(heartbeatService.getHeartbeatLogs(principal.getName()));
    }
}
