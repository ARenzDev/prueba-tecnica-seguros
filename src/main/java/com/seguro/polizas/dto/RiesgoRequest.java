package com.seguro.polizas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * DTO para la solicitud de agregar un nuevo riesgo a una póliza colectiva.
 * Usa validaciones de Bean Validation para garantizar datos correctos.
 */
public record RiesgoRequest(

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotBlank(message = "El arrendatario es obligatorio")
        String arrendatario,

        @NotBlank(message = "El arrendador es obligatorio")
        String arrendador,

        @NotNull(message = "El canon mensual es obligatorio")
        @Positive(message = "El canon mensual debe ser positivo")
        BigDecimal canonMensual
) {
}
