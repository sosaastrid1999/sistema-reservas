package com.reservas.application.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** PATRÓN OBSERVER: el sujeto. El servicio de reservas no conoce quién escucha sus cambios. */
public class PublicadorEventosReserva {
    private final List<ReservaObserver> observadores = new CopyOnWriteArrayList<>();

    public void suscribir(ReservaObserver o) { observadores.add(o); }
    public void publicar(CambioEstadoReserva evento) { observadores.forEach(o -> o.alCambiarEstado(evento)); }
}
