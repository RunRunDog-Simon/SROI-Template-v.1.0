package com.example.sroi.dto.outcome;

import jakarta.validation.constraints.*;

public class OutcomeCreateRequest {
    @NotBlank public String title;
    @NotBlank public String proxyCode;
    @NotNull @Min(1) public Integer affectedCount;
}
