package com.reservas.application.event;

/** PATRÓN OBSERVER (comportamiento): interfaz del observador. */
public interface ReservaObserver {
    void alCambiarEstado(CambioEstadoReserva evento);
}
