package com.springspree.backend.dto;

public class RegistrationResponse {

    private String status;
    private String message;
    private StudentResponse student;

    public RegistrationResponse(String status, String message, StudentResponse student) {
        this.status = status;
        this.message = message;
        this.student = student;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public StudentResponse getStudent() {
        return student;
    }
}