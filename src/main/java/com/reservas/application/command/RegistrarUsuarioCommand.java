package com.reservas.application.command;

import com.reservas.domain.Rol;

public record RegistrarUsuarioCommand(Long actorId, String nombre, String correo, Rol rol) { }
