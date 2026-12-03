package com.example.leave.controller;

import com.example.leave.entity.LeaveRequest;
import com.example.leave.exception.LeaveRequestValidationException;
import com.example.leave.service.LeaveRequestService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String listLeaveRequests(Authentication authentication, Model model) {
        List<LeaveRequest> leaveRequests = leaveRequestService.findOwnLeaveRequests(authentication);
        model.addAttribute("leaveRequests", leaveRequests);
        return "leave-request-list";
    }

    @GetMapping("/leave-requests/new")
    public String showLeaveRequestForm() {
        return "leave-request-form";
    }

    @PostMapping("/leave-requests")
    public String submitLeaveRequest(Authentication authentication,
                                     @RequestParam(required = false) String startDate,
                                     @RequestParam(required = false) String endDate,
                                     @RequestParam(required = false) String reason) {
        LocalDate parsedStartDate = parseDate(startDate, "Start date must be a valid date.");
        LocalDate parsedEndDate = parseDate(endDate, "End date must be a valid date.");
        leaveRequestService.submitLeaveRequest(authentication, parsedStartDate, parsedEndDate, reason);
        return "redirect:/";
    }

    private LocalDate parseDate(String value, String validationMessage) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new LeaveRequestValidationException(validationMessage);
        }
    }
}
