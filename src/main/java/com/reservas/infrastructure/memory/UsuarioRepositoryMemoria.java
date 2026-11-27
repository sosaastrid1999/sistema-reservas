package com.reservas.infrastructure.memory;

import com.reservas.domain.Usuario;
import com.reservas.repository.UsuarioRepository;

public class UsuarioRepositoryMemoria extends MemoriaBase<Usuario> implements UsuarioRepository {
    @Override public synchronized boolean existePorCorreo(String correo) {
        return datos.values().stream().anyMatch(u -> u.getCorreo().equalsIgnoreCase(correo));
    }
}
