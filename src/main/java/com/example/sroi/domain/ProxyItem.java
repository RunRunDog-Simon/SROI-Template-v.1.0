package com.example.sroi.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "proxy_items",
        uniqueConstraints = @UniqueConstraint(name = "uk_proxy_item_version_code", columnNames = {"proxy_version_id", "code"}))
public class ProxyItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proxy_version_id", nullable = false)
    private ProxyVersion proxyVersion;

    @Column(nullable = false, length = 80)
    private String code; // 例如: "SVB_HEALTH_IMPROVE"

    @Column(nullable = false, length = 200)
    private String name; // 例如: "健康改善"

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal unitValue; // 單位金額

    @Column(nullable = false, length = 40)
    private String unit; // 例如: "person-year", "person"

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public ProxyItem(ProxyVersion proxyVersion, String code, String name, BigDecimal unitValue, String unit) {
        this.proxyVersion = proxyVersion;
        this.code = code;
        this.name = name;
        this.unitValue = unitValue;
        this.unit = unit;
    }

    public Long getId() { return id; }
    public ProxyVersion getProxyVersion() { return proxyVersion; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public BigDecimal getUnitValue() { return unitValue; }
    public String getUnit() { return unit; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }

    public void setActive(boolean active) { this.active = active; }
    public void setName(String name) { this.name = name; }
    public void setCode(String code){ this.code = code; }
    public void setUnitValue(BigDecimal unitValue) { this.unitValue = unitValue; }
    public void setUnit(String unit) { this.unit = unit; }
}
