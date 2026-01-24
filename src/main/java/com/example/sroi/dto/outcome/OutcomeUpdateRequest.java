package com.example.sroi.dto.outcome;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class OutcomeUpdateRequest {
    @NotBlank public String title;
    @NotBlank public String proxyCode;
    @NotNull @Min(1) public Integer affectedCount;

    // 0~1
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") public BigDecimal deadweight;
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") public BigDecimal attribution;
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") public BigDecimal displacement;
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") public BigDecimal dropOff;

    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") public BigDecimal ownershipRate;
    @NotNull @DecimalMin("0.0") public BigDecimal changeRate; // 允許 >1（改善幅度）
}
