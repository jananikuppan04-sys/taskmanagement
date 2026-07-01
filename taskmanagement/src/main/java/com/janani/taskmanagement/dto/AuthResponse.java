package com.janani.taskmanagement.dto;

public class AuthResponse {

    private String token;
    private String tokenType;
    private String message;
    private String email;
    private String role;

    public AuthResponse(String token, String message, String email, String role) {
        this.token = token;
        this.tokenType = "Bearer";
        this.message = message;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}