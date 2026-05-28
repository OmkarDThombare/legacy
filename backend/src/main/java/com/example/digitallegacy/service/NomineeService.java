package com.example.digitallegacy.service;

import com.example.digitallegacy.dto.NomineeRequestDTO;
import com.example.digitallegacy.dto.NomineeRequestResponse;
import com.example.digitallegacy.dto.NomineeResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface NomineeService {
    NomineeRequestResponse submitNomineeRequest(String userEmail, NomineeRequestDTO requestDTO, MultipartFile nocFile, String ipAddress);
    List<NomineeRequestResponse> getUserNomineeRequests(String userEmail);
    List<NomineeRequestResponse> getAllNomineeRequests();
    NomineeRequestResponse approveNomineeRequest(Long requestId, String adminEmail, String ipAddress);
    NomineeRequestResponse rejectNomineeRequest(Long requestId, String remarks, String adminEmail, String ipAddress);
    List<NomineeResponse> getApprovedNominees(String userEmail);
    List<NomineeResponse> getApprovedNomineesForUser(Long userId);
    // Find where the logged-in user is registered as an approved nominee
    List<NomineeResponse> getNominationsForNominee(String nomineeEmail);
}
