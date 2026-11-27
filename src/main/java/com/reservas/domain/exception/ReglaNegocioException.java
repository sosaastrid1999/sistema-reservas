package com.reservas.domain.exception;

/** Se lanza cuando se viola una regla de negocio (RN-xx). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
