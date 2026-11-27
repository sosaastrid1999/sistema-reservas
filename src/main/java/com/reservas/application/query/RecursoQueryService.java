package com.reservas.application.query;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.EstadoRecurso;
import com.reservas.domain.Recurso;
import com.reservas.domain.Reserva;
import com.reservas.repository.RecursoRepository;
import com.reservas.repository.ReservaRepository;
import java.time.LocalDateTime;
import java.util.List;

public class RecursoQueryService {
    private final RecursoRepository recursos;
    private final ReservaRepository reservas;
    private final PoliticaPermisos permisos;

    public RecursoQueryService(RecursoRepository recursos, ReservaRepository reservas, PoliticaPermisos permisos) {
        this.recursos = recursos;
        this.reservas = reservas;
        this.permisos = permisos;
    }

    /** Consulta: ConsultarRecursosDisponibles (estado DISPONIBLE). */
    public List<Recurso> consultarRecursosDisponibles(Long actorId) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_RECURSOS);
        return recursos.findByEstado(EstadoRecurso.DISPONIBLE);
    }

    /** Recursos disponibles Y libres en un intervalo concreto (sin reservas aprobadas que se crucen). */
    public List<Recurso> consultarLibresEn(Long actorId, LocalDateTime inicio, LocalDateTime fin) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_RECURSOS);
        return recursos.findByEstado(EstadoRecurso.DISPONIBLE).stream()
                .filter(r -> reservas.findAprobadasPorRecurso(r.getId()).stream()
                        .noneMatch(a -> inicio.isBefore(a.getFechaFin()) && fin.isAfter(a.getFechaInicio())))
                .toList();
    }

    public List<Recurso> consultarTodos(Long actorId) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_RECURSOS);
        return recursos.findAll();
    }
}
