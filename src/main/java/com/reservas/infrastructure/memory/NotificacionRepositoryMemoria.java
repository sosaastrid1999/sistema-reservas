package com.reservas.infrastructure.memory;

import com.reservas.domain.Notificacion;
import com.reservas.repository.NotificacionRepository;
import java.util.List;

public class NotificacionRepositoryMemoria extends MemoriaBase<Notificacion> implements NotificacionRepository {
    @Override public synchronized List<Notificacion> findByUsuarioId(Long usuarioId) {
        return datos.values().stream().filter(n -> n.getUsuario().getId().equals(usuarioId)).toList();
    }
}
