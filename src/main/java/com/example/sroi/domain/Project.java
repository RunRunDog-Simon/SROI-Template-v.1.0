package com.example.sroi.domain;

import com.example.sroi.domain.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "projects")
public class Project {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status = ProjectStatus.DRAFT;

    // Project 綁定固定版本
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proxy_version_id", nullable = false)
    private ProxyVersion proxyVersion;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();


    public Project(String name, ProxyVersion proxyVersion) {
        this.name = name;
        this.proxyVersion = proxyVersion;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public ProjectStatus getStatus() { return status; }
    public ProxyVersion getProxyVersion() { return proxyVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setName(String name) { this.name = name; }
    public void setStatus(ProjectStatus status) { this.status = status; }
}