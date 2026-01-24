package com.example.sroi.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "outcomes")
public class Outcome {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false, length = 200)
    private String title;

    // 用 code 對應 ProxyItem（由 Project.proxyVersion 決定實際 unitValue）
    @Column(nullable = false, length = 80)
    private String proxyCode;

    @Column(nullable = false)
    private Integer affectedCount; // 受影響人數/次數（你 MVP 先用整數）

    // 0~1（比例）
    @Column(nullable = false, precision = 6, scale = 4) private BigDecimal deadweight = BigDecimal.ZERO;
    @Column(nullable = false, precision = 6, scale = 4) private BigDecimal attribution = BigDecimal.ZERO;
    @Column(nullable = false, precision = 6, scale = 4) private BigDecimal displacement = BigDecimal.ZERO;
    @Column(nullable = false, precision = 6, scale = 4) private BigDecimal dropOff = BigDecimal.ZERO;

    @Column(nullable = false, precision = 6, scale = 4) private BigDecimal ownershipRate = BigDecimal.ONE;
    @Column(nullable = false, precision = 10, scale = 4) private BigDecimal changeRate = BigDecimal.ONE;

    @Column(nullable = false)
    private boolean wellDefined = false;

    @Column(precision = 18, scale = 2)
    private BigDecimal calculatedValue; // 最新計算值（方便查詢）

    private Instant lastCalculatedAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Outcome(Project project, String title, String proxyCode, Integer affectedCount) {
        this.project = project;
        this.title = title;
        this.proxyCode = proxyCode;
        this.affectedCount = affectedCount;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public String getTitle() { return title; }
    public String getProxyCode() { return proxyCode; }
    public Integer getAffectedCount() { return affectedCount; }
    public BigDecimal getDeadweight() { return deadweight; }
    public BigDecimal getAttribution() { return attribution; }
    public BigDecimal getDisplacement() { return displacement; }
    public BigDecimal getDropOff() { return dropOff; }
    public BigDecimal getOwnershipRate() { return ownershipRate; }
    public BigDecimal getChangeRate() { return changeRate; }
    public boolean isWellDefined() { return wellDefined; }
    public BigDecimal getCalculatedValue() { return calculatedValue; }
    public Instant getLastCalculatedAt() { return lastCalculatedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setTitle(String title) { this.title = title; }
    public void setProxyCode(String proxyCode) { this.proxyCode = proxyCode; }
    public void setAffectedCount(Integer affectedCount) { this.affectedCount = affectedCount; }
    public void setDeadweight(BigDecimal v) { this.deadweight = v; }
    public void setAttribution(BigDecimal v) { this.attribution = v; }
    public void setDisplacement(BigDecimal v) { this.displacement = v; }
    public void setDropOff(BigDecimal v) { this.dropOff = v; }
    public void setOwnershipRate(BigDecimal v) { this.ownershipRate = v; }
    public void setChangeRate(BigDecimal v) { this.changeRate = v; }

    public void setWellDefined(boolean wellDefined) { this.wellDefined = wellDefined; }
    public void setCalculatedValue(BigDecimal calculatedValue) { this.calculatedValue = calculatedValue; }
    public void setLastCalculatedAt(Instant lastCalculatedAt) { this.lastCalculatedAt = lastCalculatedAt; }
}
