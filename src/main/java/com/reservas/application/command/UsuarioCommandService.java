package com.reservas.application.command;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.Usuario;
import com.reservas.domain.exception.ReglaNegocioException;
import com.reservas.repository.UsuarioRepository;

public class UsuarioCommandService {
    private final UsuarioRepository usuarios;
    private final PoliticaPermisos permisos;

    // Inyección de dependencias por constructor: el servicio no crea repositorios concretos.
    public UsuarioCommandService(UsuarioRepository usuarios, PoliticaPermisos permisos) {
        this.usuarios = usuarios;
        this.permisos = permisos;
    }

    public Usuario registrar(RegistrarUsuarioCommand c) {
        permisos.autorizar(c.actorId(), Operacion.REGISTRAR_USUARIO);
        Usuario nuevo = new Usuario(c.nombre(), c.correo(), c.rol());
        if (usuarios.existePorCorreo(nuevo.getCorreo())) throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        return usuarios.save(nuevo);
    }
}
