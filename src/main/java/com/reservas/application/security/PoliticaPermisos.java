package com.reservas.application.security;

import static com.reservas.application.security.Operacion.*;

import com.reservas.domain.Rol;
import com.reservas.domain.Usuario;
import com.reservas.domain.exception.AccesoDenegadoException;
import com.reservas.domain.exception.EntidadNoEncontradaException;
import com.reservas.repository.UsuarioRepository;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Matriz rol -> operaciones permitidas (RN-05, RN-06). Atributo de calidad: seguridad. */
public class PoliticaPermisos {
    private final Map<Rol, Set<Operacion>> matriz = new EnumMap<>(Rol.class);
    private final UsuarioRepository usuarios;

    public PoliticaPermisos(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
        matriz.put(Rol.ADMINISTRADOR, EnumSet.of(REGISTRAR_USUARIO, CONSULTAR_USUARIOS, REGISTRAR_RECURSO,
                MODIFICAR_RECURSO, CAMBIAR_ESTADO_RECURSO, CONSULTAR_RECURSOS, CREAR_RESERVA, CANCELAR_RESERVA,
                CONSULTAR_RESERVAS_PROPIAS, CONSULTAR_TODAS_RESERVAS, VER_REPORTES));
        matriz.put(Rol.SOLICITANTE, EnumSet.of(CONSULTAR_RECURSOS, CREAR_RESERVA, CANCELAR_RESERVA,
                CONSULTAR_RESERVAS_PROPIAS));
        matriz.put(Rol.RESPONSABLE, EnumSet.of(CONSULTAR_RECURSOS, APROBAR_RESERVA, RECHAZAR_RESERVA,
                CANCELAR_RESERVA, CONSULTAR_RESERVAS_PROPIAS, CONSULTAR_TODAS_RESERVAS, VER_REPORTES));
    }

    public boolean permite(Rol rol, Operacion op) { return matriz.get(rol).contains(op); }

    /** Resuelve al actor y verifica que su rol permita la operación; si no, lanza AccesoDenegadoException. */
    public Usuario autorizar(Long actorId, Operacion op) {
        Usuario actor = usuarios.findById(actorId)
                .orElseThrow(() -> new EntidadNoEncontradaException("Usuario " + actorId + " no existe"));
        if (!actor.isActivo()) throw new AccesoDenegadoException("El usuario " + actor.getNombre() + " está inactivo");
        if (!permite(actor.getRol(), op)) {
            throw new AccesoDenegadoException("El rol " + actor.getRol() + " no puede ejecutar " + op);
        }
        return actor;
    }
}
