package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.MessageResponse;
import com.example.digitallegacy.dto.NomineeRequestDTO;
import com.example.digitallegacy.dto.NomineeRequestResponse;
import com.example.digitallegacy.dto.NomineeResponse;
import com.example.digitallegacy.service.NomineeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/nominees")
public class NomineeController {

    private final NomineeService nomineeService;

    public NomineeController(NomineeService nomineeService) {
        this.nomineeService = nomineeService;
    }

    @PostMapping(value = "/request", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NomineeRequestResponse> submitRequest(
            @RequestParam("nomineeName") String nomineeName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("relationshipType") String relationshipType,
            @RequestPart("nocFile") MultipartFile nocFile,
            Principal principal,
            HttpServletRequest servletRequest) {
        
        NomineeRequestDTO dto = NomineeRequestDTO.builder()
                .nomineeName(nomineeName)
                .email(email)
                .phone(phone)
                .relationshipType(relationshipType)
                .build();
        
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(nomineeService.submitNomineeRequest(principal.getName(), dto, nocFile, ip));
    }

    @GetMapping("/requests/my")
    public ResponseEntity<List<NomineeRequestResponse>> getMyRequests(Principal principal) {
        return ResponseEntity.ok(nomineeService.getUserNomineeRequests(principal.getName()));
    }

    @GetMapping("/requests/all")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<NomineeRequestResponse>> getAllRequests() {
        return ResponseEntity.ok(nomineeService.getAllNomineeRequests());
    }

    @PostMapping("/requests/{requestId}/approve")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<NomineeRequestResponse> approveRequest(
            @PathVariable Long requestId,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(nomineeService.approveNomineeRequest(requestId, principal.getName(), ip));
    }

    @PostMapping("/requests/{requestId}/reject")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<NomineeRequestResponse> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam("remarks") String remarks,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(nomineeService.rejectNomineeRequest(requestId, remarks, principal.getName(), ip));
    }

    @GetMapping("/my")
    public ResponseEntity<List<NomineeResponse>> getMyApprovedNominees(Principal principal) {
        return ResponseEntity.ok(nomineeService.getApprovedNominees(principal.getName()));
    }

    @GetMapping("/nominations")
    @PreAuthorize("hasAnyRole('ROLE_NOMINEE', 'ROLE_USER')")
    public ResponseEntity<List<NomineeResponse>> getMyNominations(Principal principal) {
        return ResponseEntity.ok(nomineeService.getNominationsForNominee(principal.getName()));
    }
}
