package com.seguro.polizas.dto;

/**
 * DTO para enviar eventos al CORE transaccional legado (mock).
 */
public record CoreEventoRequest(
        String evento,
        Long polizaId
) {
}
