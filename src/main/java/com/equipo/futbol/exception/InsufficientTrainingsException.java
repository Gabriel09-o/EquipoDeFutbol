package com.equipo.futbol.exception;

/**
 * Se lanza cuando no hay suficientes entrenamientos registrados en la semana.
 */
public class InsufficientTrainingsException extends RuntimeException {
    public InsufficientTrainingsException(String message) {
        super(message);
    }
}
