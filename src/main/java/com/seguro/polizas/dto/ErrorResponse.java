package com.seguro.polizas.dto;

import java.time.LocalDateTime;

/**
 * DTO estándar para respuestas de error del API.
 * Centraliza el formato de errores para consistencia.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
