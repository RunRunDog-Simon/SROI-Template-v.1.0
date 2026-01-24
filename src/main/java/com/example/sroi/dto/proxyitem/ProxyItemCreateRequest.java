package com.example.sroi.dto.proxyitem;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProxyItemCreateRequest {
    @NotBlank public String code;
    @NotBlank public String name;
    @NotNull @DecimalMin("0.00") public BigDecimal unitValue;
    @NotBlank public String unit;
}
