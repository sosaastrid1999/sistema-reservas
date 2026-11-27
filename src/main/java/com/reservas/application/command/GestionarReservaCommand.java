package com.reservas.application.command;

/** Comando para aprobar, rechazar o cancelar una reserva existente. */
public record GestionarReservaCommand(Long actorId, Long reservaId) { }
