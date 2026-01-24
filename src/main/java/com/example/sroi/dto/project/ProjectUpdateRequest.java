package com.example.sroi.dto.project;

import jakarta.validation.constraints.NotBlank;

public class ProjectUpdateRequest {
    @NotBlank
    public String name;
}
