package com.seguro.polizas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de respuesta al renovar una póliza.
 * Muestra el comparativo entre canon anterior y nuevo, junto con la prima recalculada.
 */
public record RenovacionResponse(
        Long polizaId,
        String estado,
        BigDecimal canonAnterior,
        BigDecimal canonNuevo,
        BigDecimal primaNueva,
        LocalDate nuevaFechaFin
) {
}
