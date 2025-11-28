package com.TVP.Pagos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CardChargeDTO(
        @NotNull @Positive BigDecimal amount
) {}
