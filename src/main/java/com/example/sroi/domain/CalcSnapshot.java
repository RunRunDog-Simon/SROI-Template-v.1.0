package com.example.sroi.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "calc_snapshots")
public class CalcSnapshot {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long projectId;

    @Column(nullable = false)
    private Long outcomeId;

    @Column(nullable = false, length = 80)
    private String actor; // username

    @Column(nullable = false)
    private Long proxyVersionId;

    @Column(nullable = false, length = 80)
    private String proxyCode;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal finalValue;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Lob
    @Column(nullable = false)
    private String inputsJson;

    @Lob
    @Column(nullable = false)
    private String breakdownJson;

    public CalcSnapshot(Long projectId, Long outcomeId, String actor,
                        Long proxyVersionId, String proxyCode,
                        BigDecimal finalValue, String inputsJson, String breakdownJson) {
        this.projectId = projectId;
        this.outcomeId = outcomeId;
        this.actor = actor;
        this.proxyVersionId = proxyVersionId;
        this.proxyCode = proxyCode;
        this.finalValue = finalValue;
        this.inputsJson = inputsJson;
        this.breakdownJson = breakdownJson;
    }

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getOutcomeId() { return outcomeId; }
    public String getActor() { return actor; }
    public Long getProxyVersionId() { return proxyVersionId; }
    public String getProxyCode() { return proxyCode; }
    public BigDecimal getFinalValue() { return finalValue; }
    public Instant getCreatedAt() { return createdAt; }
    public String getInputsJson() { return inputsJson; }
    public String getBreakdownJson() { return breakdownJson; }
}
