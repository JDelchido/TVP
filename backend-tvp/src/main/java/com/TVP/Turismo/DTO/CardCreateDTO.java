package com.TVP.Turismo.DTO;
import jakarta.validation.constraints.*;

public record CardCreateDTO(
        @NotNull Long clienteId,
        @NotBlank String brand,
        @Pattern(regexp="\\d{4}") String last4
){};
