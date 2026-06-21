package com.seguro.polizas.exception;

/**
 * Excepción cuando un recurso no se encuentra en la base de datos.
 * Retorna HTTP 404 (Not Found).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
