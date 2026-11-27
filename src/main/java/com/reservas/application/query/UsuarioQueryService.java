package com.reservas.application.query;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.Usuario;
import com.reservas.repository.UsuarioRepository;
import java.util.List;

public class UsuarioQueryService {
    private final UsuarioRepository usuarios;
    private final PoliticaPermisos permisos;

    public UsuarioQueryService(UsuarioRepository usuarios, PoliticaPermisos permisos) {
        this.usuarios = usuarios;
        this.permisos = permisos;
    }

    public List<Usuario> consultarUsuarios(Long actorId) {
        permisos.autorizar(actorId, Operacion.CONSULTAR_USUARIOS);
        return usuarios.findAll();
    }
}
