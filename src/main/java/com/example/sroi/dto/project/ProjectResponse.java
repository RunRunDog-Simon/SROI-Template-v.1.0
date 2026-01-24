package com.example.sroi.dto.project;

import com.example.sroi.domain.enums.ProjectStatus;
import java.time.Instant;

public class ProjectResponse {
    public Long id;
    public String name;
    public ProjectStatus status;
    public Long proxyVersionId;
    public String proxyVersionCode;
    public Instant createdAt;
    public Instant updatedAt;
}
