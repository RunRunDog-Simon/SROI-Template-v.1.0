package com.example.sroi.dto.calc;

import java.math.BigDecimal;
import java.time.Instant;

public class CalcSnapshotResponse {
    public Long id;
    public Long projectId;
    public Long outcomeId;
    public String actor;
    public Long proxyVersionId;
    public String proxyCode;
    public BigDecimal finalValue;
    public Instant createdAt;
    public String inputsJson;
    public String breakdownJson;
}
