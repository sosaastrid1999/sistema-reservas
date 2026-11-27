package com.reservas.application.command;

import com.reservas.domain.TipoRecurso;

public record RegistrarRecursoCommand(Long actorId, String nombre, TipoRecurso tipo, String descripcion, String ubicacion) { }
