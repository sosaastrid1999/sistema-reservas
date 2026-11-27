package com.reservas.domain.exception;

/** Se lanza cuando el rol del usuario no permite la operación (RN-05). */
public class AccesoDenegadoException extends RuntimeException {
    public AccesoDenegadoException(String mensaje) { super(mensaje); }
}
