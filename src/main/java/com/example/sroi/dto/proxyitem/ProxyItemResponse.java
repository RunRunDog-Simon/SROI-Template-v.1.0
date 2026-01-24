package com.example.sroi.dto.proxyitem;

import java.math.BigDecimal;
import java.time.Instant;

public class ProxyItemResponse {
    public Long id;
    public Long proxyVersionId;
    public String code;
    public String name;
    public BigDecimal unitValue;
    public String unit;
    public boolean active;
    public Instant createdAt;
}
