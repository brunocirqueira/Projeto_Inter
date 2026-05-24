package com.biotech.dto;

import jakarta.validation.constraints.*;

/**
 * Corpo JSON do POST /api/medicoes.
 * Campos enviados pelo formulário de avaliação no Bio-Tech.html.
 */
public record NovaMedicaoRequest(
        @NotNull @Positive Double pesoKg,
        @NotNull @Positive Double alturaCm,
        @NotNull @Min(1) @Max(120) Integer idade,
        @NotBlank @Pattern(regexp = "[MF]") String sexo // Apenas M ou F.
) {}
