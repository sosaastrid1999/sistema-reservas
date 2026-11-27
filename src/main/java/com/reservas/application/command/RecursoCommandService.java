package com.reservas.application.command;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.EstadoRecurso;
import com.reservas.domain.Recurso;
import com.reservas.domain.TipoRecurso;
import com.reservas.domain.exception.EntidadNoEncontradaException;
import com.reservas.repository.RecursoRepository;

public class RecursoCommandService {
    private final RecursoRepository recursos;
    private final PoliticaPermisos permisos;

    public RecursoCommandService(RecursoRepository recursos, PoliticaPermisos permisos) {
        this.recursos = recursos;
        this.permisos = permisos;
    }

    /** Comando: RegistrarRecurso. */
    public Recurso registrar(RegistrarRecursoCommand c) {
        permisos.autorizar(c.actorId(), Operacion.REGISTRAR_RECURSO);
        return recursos.save(new Recurso(c.nombre(), c.tipo(), c.descripcion(), c.ubicacion()));
    }

    public Recurso modificar(Long actorId, Long recursoId, String nombre, TipoRecurso tipo, String descripcion, String ubicacion) {
        permisos.autorizar(actorId, Operacion.MODIFICAR_RECURSO);
        Recurso r = buscar(recursoId);
        r.actualizar(nombre, tipo, descripcion, ubicacion);
        return recursos.save(r);
    }

    public Recurso cambiarEstado(Long actorId, Long recursoId, EstadoRecurso nuevoEstado) {
        permisos.autorizar(actorId, Operacion.CAMBIAR_ESTADO_RECURSO);
        Recurso r = buscar(recursoId);
        r.setEstado(nuevoEstado);
        return recursos.save(r);
    }

    private Recurso buscar(Long id) {
        return recursos.findById(id).orElseThrow(() -> new EntidadNoEncontradaException("Recurso " + id + " no existe"));
    }
}
