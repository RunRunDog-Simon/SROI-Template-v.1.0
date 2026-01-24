package com.example.sroi.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProjectCreateRequest {
    @NotBlank
    public String name;

    @NotNull
    public Long proxyVersionId;
}
