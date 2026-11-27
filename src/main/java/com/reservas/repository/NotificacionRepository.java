package com.reservas.repository;

import com.reservas.domain.Notificacion;
import java.util.List;

public interface NotificacionRepository extends Repositorio<Notificacion> {
    List<Notificacion> findByUsuarioId(Long usuarioId);
}
