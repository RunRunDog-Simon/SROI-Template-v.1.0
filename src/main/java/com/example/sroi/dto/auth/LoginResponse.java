package com.example.sroi.dto.auth;

public class LoginResponse {
    public String tokenType = "Bearer";
    public String accessToken;
    public String username;
    public String role;

    public LoginResponse(String accessToken, String username, String role) {
        this.accessToken = accessToken;
        this.username = username;
        this.role = role;
    }
}
