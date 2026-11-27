package com.reservas.domain.exception;

/** Se lanza cuando la aprobación se solaparía con otra reserva aprobada (RN-04). */
public class ConflictoHorarioException extends ReglaNegocioException {
    public ConflictoHorarioException(String mensaje) { super(mensaje); }
}
