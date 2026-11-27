package com.reservas.application.command;

import java.time.LocalDateTime;

public record CrearReservaCommand(Long actorId, Long recursoId, LocalDateTime inicio, LocalDateTime fin, String motivo) { }
