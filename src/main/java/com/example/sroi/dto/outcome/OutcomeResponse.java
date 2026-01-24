package com.example.sroi.dto.outcome;

import java.math.BigDecimal;
import java.time.Instant;

public class OutcomeResponse {
    public Long id;
    public Long projectId;

    public String title;
    public String proxyCode;
    public Integer affectedCount;

    public BigDecimal deadweight;
    public BigDecimal attribution;
    public BigDecimal displacement;
    public BigDecimal dropOff;
    public BigDecimal ownershipRate;
    public BigDecimal changeRate;

    public boolean wellDefined;

    public BigDecimal calculatedValue;
    public Instant lastCalculatedAt;

    public Instant createdAt;
    public Instant updatedAt;
}
