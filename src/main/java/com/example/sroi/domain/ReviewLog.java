package com.example.sroi.domain;

import com.example.sroi.domain.enums.ReviewAction;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "review_logs")
public class ReviewLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long projectId;

    @Column(nullable = false, length = 80)
    private String actorUsername;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewAction action;

    @Column(length = 1000)
    private String reason; // return reason; submit/approve 可為 null

    @Column(nullable = false)
    private Instant createdAt = Instant.now();


    public ReviewLog(Long projectId, String actorUsername, ReviewAction action, String reason) {
        this.projectId = projectId;
        this.actorUsername = actorUsername;
        this.action = action;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getActorUsername() { return actorUsername; }
    public ReviewAction getAction() { return action; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
