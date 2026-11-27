package com.reservas.repository;

import com.reservas.domain.Usuario;

public interface UsuarioRepository extends Repositorio<Usuario> {
    boolean existePorCorreo(String correo);
}
