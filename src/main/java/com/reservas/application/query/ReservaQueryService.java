package com.reservas.application.query;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.EstadoReserva;
import com.reservas.domain.HistorialReserva;
import com.reservas.domain.Reserva;
import com.reservas.domain.Usuario;
import com.reservas.domain.exception.AccesoDenegadoException;
import com.reservas.repository.HistorialRepository;
import com.reservas.repository.ReservaRepository;
import java.util.List;

/** Lado de LECTURA del CQRS: nunca modifica el estado del sistema. */
public class ReservaQueryService {
    private final ReservaRepository reservas;
    private final HistorialRepository historial;
    private final PoliticaPermisos permisos;

    public ReservaQueryService(ReservaRepository reservas, HistorialRepository historial, PoliticaPermisos permisos) {
        this.reservas = reservas;
        this.historial = historial;
        this.permisos = permisos;
    }

    /** Consulta: ConsultarReservasPorEstado. */
    public List<Reserva> consultarPorEstado(Long actorId, EstadoReserva estado) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_TODAS_RESERVAS);
        return reservas.findByEstado(estado);
    }

    /** Consulta: ConsultarReservasPorUsuario. Un solicitante solo ve las suyas (RN-06). */
    public List<Reserva> consultarPorUsuario(Long actorId, Long usuarioId) {
        Usuario actor = permisos.autorizar(actorId, Operacion.CONSULTAR_RESERVAS_PROPIAS);
        boolean esPropia = actor.getId().equals(usuarioId);
        if (!esPropia && !permisos.permite(actor.getRol(), Operacion.CONSULTAR_TODAS_RESERVAS)) {
            throw new AccesoDenegadoException("Solo puede consultar sus propias reservas");
        }
        return reservas.findByUsuarioId(usuarioId);
    }

    public List<Reserva> consultarPorRecurso(Long actorId, Long recursoId) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_TODAS_RESERVAS);
        return reservas.findByRecursoId(recursoId);
    }

    public List<HistorialReserva> consultarHistorial(Long actorId, Long reservaId) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_TODAS_RESERVAS);
        return historial.findByReservaId(reservaId);
    }
}
