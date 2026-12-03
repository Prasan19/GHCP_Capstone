package com.example.leave.exception;

public class LeaveRequestValidationException extends RuntimeException {

    public LeaveRequestValidationException(String message) {
        super(message);
    }
}
