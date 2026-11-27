package com.reservas.application.command;

import com.reservas.application.event.CambioEstadoReserva;
import com.reservas.application.event.PublicadorEventosReserva;
import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.EstadoReserva;
import com.reservas.domain.HistorialReserva;
import com.reservas.domain.Recurso;
import com.reservas.domain.Reserva;
import com.reservas.domain.Rol;
import com.reservas.domain.Usuario;
import com.reservas.domain.exception.AccesoDenegadoException;
import com.reservas.domain.exception.ConflictoHorarioException;
import com.reservas.domain.exception.EntidadNoEncontradaException;
import com.reservas.domain.exception.ReglaNegocioException;
import com.reservas.repository.HistorialRepository;
import com.reservas.repository.RecursoRepository;
import com.reservas.repository.ReservaRepository;

/**
 * Lado de ESCRITURA del CQRS: CrearReserva, AprobarReserva, RechazarReserva, CancelarReserva.
 * Cada operación valida, cambia el estado, registra el historial (RN-08) y publica el evento (Observer).
 */
public class ReservaCommandService {
    private final RecursoRepository recursos;
    private final ReservaRepository reservas;
    private final HistorialRepository historial;
    private final PoliticaPermisos permisos;
    private final PublicadorEventosReserva eventos;

    public ReservaCommandService(RecursoRepository recursos, ReservaRepository reservas, HistorialRepository historial,
                                 PoliticaPermisos permisos, PublicadorEventosReserva eventos) {
        this.recursos = recursos;
        this.reservas = reservas;
        this.historial = historial;
        this.permisos = permisos;
        this.eventos = eventos;
    }

    /** Comando: CrearReserva. Nace en estado PENDIENTE. */
    public synchronized Reserva crear(CrearReservaCommand c) {
        Usuario actor = permisos.autorizar(c.actorId(), Operacion.CREAR_RESERVA);
        Recurso recurso = recursos.findById(c.recursoId())
                .orElseThrow(() -> new EntidadNoEncontradaException("Recurso " + c.recursoId() + " no existe"));  // RN-01
        if (!recurso.estaDisponible()) {
            throw new ReglaNegocioException("El recurso '" + recurso.getNombre() + "' está en estado " + recurso.getEstado()); // RN-03
        }
        Reserva reserva = reservas.save(new Reserva(actor, recurso, c.inicio(), c.fin(), c.motivo())); // RN-02 se valida en el constructor
        historial.save(new HistorialReserva(reserva, null, EstadoReserva.PENDIENTE, actor));
        return reserva;
    }

    /**
     * Comando: AprobarReserva. Es synchronized para que dos aprobaciones simultáneas del mismo recurso
     * no pasen la validación a la vez (ver ADR 005).
     */
    public synchronized Reserva aprobar(GestionarReservaCommand c) {
        Usuario actor = permisos.autorizar(c.actorId(), Operacion.APROBAR_RESERVA);  // RN-05
        Reserva reserva = buscar(c.reservaId());
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaNegocioException("Una reserva cancelada no puede aprobarse; debe crearse una nueva solicitud"); // RN-07
        }
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden aprobar reservas PENDIENTES (estado actual: " + reserva.getEstado() + ")");
        }
        if (!reserva.getRecurso().estaDisponible()) {
            throw new ReglaNegocioException("El recurso '" + reserva.getRecurso().getNombre() + "' está en estado "
                    + reserva.getRecurso().getEstado() + " y no puede reservarse");  // RN-03
        }
        boolean hayConflicto = reservas.findAprobadasPorRecurso(reserva.getRecurso().getId()).stream()
                .anyMatch(reserva::solapaCon);
        if (hayConflicto) {
            throw new ConflictoHorarioException("El recurso '" + reserva.getRecurso().getNombre()
                    + "' ya tiene una reserva aprobada que se cruza con ese horario");  // RN-04
        }
        return cambiarEstado(reserva, EstadoReserva.APROBADA, actor);
    }

    /** Comando: RechazarReserva. */
    public synchronized Reserva rechazar(GestionarReservaCommand c) {
        Usuario actor = permisos.autorizar(c.actorId(), Operacion.RECHAZAR_RESERVA);
        Reserva reserva = buscar(c.reservaId());
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo se pueden rechazar reservas PENDIENTES (estado actual: " + reserva.getEstado() + ")");
        }
        return cambiarEstado(reserva, EstadoReserva.RECHAZADA, actor);
    }

    /** Comando: CancelarReserva. Un solicitante solo puede cancelar las suyas. */
    public synchronized Reserva cancelar(GestionarReservaCommand c) {
        Usuario actor = permisos.autorizar(c.actorId(), Operacion.CANCELAR_RESERVA);
        Reserva reserva = buscar(c.reservaId());
        if (actor.getRol() == Rol.SOLICITANTE && !reserva.getUsuario().getId().equals(actor.getId())) {
            throw new AccesoDenegadoException("Un solicitante solo puede cancelar sus propias reservas");
        }
        if (reserva.getEstado() != EstadoReserva.PENDIENTE && reserva.getEstado() != EstadoReserva.APROBADA) {
            throw new ReglaNegocioException("No se puede cancelar una reserva en estado " + reserva.getEstado());
        }
        return cambiarEstado(reserva, EstadoReserva.CANCELADA, actor);
    }

    // Único punto donde cambia el estado: garantiza historial y notificación en todos los casos (RN-08, RN-09).
    private Reserva cambiarEstado(Reserva reserva, EstadoReserva nuevo, Usuario responsable) {
        EstadoReserva anterior = reserva.getEstado();
        reserva.setEstado(nuevo);
        reservas.save(reserva);
        historial.save(new HistorialReserva(reserva, anterior, nuevo, responsable));
        eventos.publicar(new CambioEstadoReserva(reserva, anterior, nuevo, responsable));
        return reserva;
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id).orElseThrow(() -> new EntidadNoEncontradaException("Reserva " + id + " no existe"));
    }
}
