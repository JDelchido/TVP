package com.TVP.Turismo.DTO;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;


public record CardTopupDTO (
        @NotNull @Positive BigDecimal amount
) {}
