package com.reservas.application.query;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.Notificacion;
import com.reservas.domain.Usuario;
import com.reservas.domain.exception.AccesoDenegadoException;
import com.reservas.repository.NotificacionRepository;
import java.util.List;

public class NotificacionQueryService {
    private final NotificacionRepository notificaciones;
    private final PoliticaPermisos permisos;

    public NotificacionQueryService(NotificacionRepository notificaciones, PoliticaPermisos permisos) {
        this.notificaciones = notificaciones;
        this.permisos = permisos;
    }

    public List<Notificacion> consultarPorUsuario(Long actorId, Long usuarioId) {
        Usuario actor = permisos.autorizar(actorId, Operacion.CONSULTAR_RESERVAS_PROPIAS);
        if (!actor.getId().equals(usuarioId) && !permisos.permite(actor.getRol(), Operacion.CONSULTAR_TODAS_RESERVAS)) {
            throw new AccesoDenegadoException("Solo puede consultar sus propias notificaciones");
        }
        return notificaciones.findByUsuarioId(usuarioId);
    }
}
