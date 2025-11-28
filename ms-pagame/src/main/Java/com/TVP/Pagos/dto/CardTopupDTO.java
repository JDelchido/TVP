package com.TVP.Pagos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CardTopupDTO(
        @NotNull @Positive BigDecimal amount
) {}
