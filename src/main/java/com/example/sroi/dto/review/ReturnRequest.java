package com.example.sroi.dto.review;

import jakarta.validation.constraints.NotBlank;

public class ReturnRequest {
    @NotBlank
    public String reason;
}