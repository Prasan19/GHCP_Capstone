package com.example.leave.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LeaveRequestValidationException.class)
    public String handleValidationError(LeaveRequestValidationException exception, Model model) {
        model.addAttribute("errorMessage", exception.getMessage());
        return "leave-request-form";
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccessError(DataAccessException exception, Model model) {
        LOGGER.error("Unexpected data access failure while processing a leave request. Exception type: {}",
                exception.getClass().getName());
        model.addAttribute("errorMessage", "Unable to save the leave request. Please try again.");
        return "leave-request-form";
    }
}
