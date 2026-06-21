package com.seguro.polizas.exception;

/**
 * Excepción para violaciones de reglas de negocio.
 * Retorna HTTP 422 (Unprocessable Entity).
 *
 * Ejemplos: renovar póliza cancelada, agregar riesgo a póliza individual.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
