package com.example.leave.service;

import com.example.leave.entity.LeaveRequest;
import com.example.leave.exception.LeaveRequestValidationException;
import com.example.leave.repository.LeaveRequestRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
    }

    public LeaveRequest submitLeaveRequest(Authentication authentication,
                                           LocalDate startDate,
                                           LocalDate endDate,
                                           String reason) {
        String employeeUsername = requireAuthenticatedUsername(authentication);
        validateRequest(startDate, endDate, reason);

        LeaveRequest request = new LeaveRequest(
                employeeUsername,
                startDate,
                endDate,
                reason.trim()
        );
        return leaveRequestRepository.save(request);
    }

    public List<LeaveRequest> findOwnLeaveRequests(Authentication authentication) {
        String employeeUsername = requireAuthenticatedUsername(authentication);
        return leaveRequestRepository.findByEmployeeUsername(employeeUsername);
    }

    public void validateRequest(LocalDate startDate, LocalDate endDate, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new LeaveRequestValidationException("Reason is required.");
        }
        if (startDate == null) {
            throw new LeaveRequestValidationException("Start date is required.");
        }
        if (endDate == null) {
            throw new LeaveRequestValidationException("End date is required.");
        }

        LocalDate today = LocalDate.now();
        if (startDate.isBefore(today)) {
            throw new LeaveRequestValidationException("Start date cannot be in the past.");
        }
        if (endDate.isBefore(today)) {
            throw new LeaveRequestValidationException("End date cannot be in the past.");
        }
        if (endDate.isBefore(startDate)) {
            throw new LeaveRequestValidationException("End date cannot be before start date.");
        }
    }

    private String requireAuthenticatedUsername(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new LeaveRequestValidationException("Authentication is required.");
        }

        String username = authentication.getName();
        if (username == null || username.isBlank()) {
            throw new LeaveRequestValidationException("Authentication is required.");
        }
        return username;
    }
}
