package com.equipo.futbol.exception;

/**
 * Se lanza cuando se intenta registrar una sesión que ya existe para esa semana.
 */
public class DuplicateSessionException extends RuntimeException {
    public DuplicateSessionException(String message) {
        super(message);
    }
}
