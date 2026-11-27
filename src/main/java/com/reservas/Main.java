package com.reservas;

import com.reservas.application.command.*;
import com.reservas.config.Contenedor;
import com.reservas.domain.*;
import com.reservas.domain.exception.*;
import java.time.LocalDateTime;

/** Demostración de consola con los escenarios principales del sistema. */
public class Main {
    public static void main(String[] args) {
        Contenedor app = new Contenedor();
        Long admin = app.adminInicialId;

        titulo("1. Registro de usuarios y recursos");
        Usuario ana = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Ana Pérez", "ana@org.com", Rol.SOLICITANTE));
        Usuario luis = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Luis Gómez", "luis@org.com", Rol.SOLICITANTE));
        Usuario rita = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Rita Mora", "rita@org.com", Rol.RESPONSABLE));
        app.usuarioQueries.consultarUsuarios(admin).forEach(System.out::println);
        Recurso lab = app.recursoCommands.registrar(new RegistrarRecursoCommand(admin, "Laboratorio 1", TipoRecurso.LABORATORIO, "20 equipos", "Bloque B"));
        Recurso sala = app.recursoCommands.registrar(new RegistrarRecursoCommand(admin, "Sala de reuniones 2", TipoRecurso.SALA_REUNIONES, "10 personas", "Piso 3"));
        app.recursoQueries.consultarRecursosDisponibles(ana.getId()).forEach(System.out::println);

        titulo("2. Crear y aprobar una reserva");
        LocalDateTime d = LocalDateTime.of(2026, 12, 1, 0, 0);
        Reserva r1 = app.reservaCommands.crear(new CrearReservaCommand(ana.getId(), lab.getId(), d.withHour(8), d.withHour(10), "Clase de redes"));
        System.out.println(r1);
        System.out.println(app.reservaCommands.aprobar(new GestionarReservaCommand(rita.getId(), r1.getId())));

        titulo("3. Conflicto de horario (9-11 contra 8-10)");
        Reserva r2 = app.reservaCommands.crear(new CrearReservaCommand(luis.getId(), lab.getId(), d.withHour(9), d.withHour(11), "Taller"));
        intentar(() -> app.reservaCommands.aprobar(new GestionarReservaCommand(rita.getId(), r2.getId())));

        titulo("4. Reserva consecutiva (10-12) sí es válida");
        Reserva r3 = app.reservaCommands.crear(new CrearReservaCommand(luis.getId(), lab.getId(), d.withHour(10), d.withHour(12), "Taller"));
        System.out.println(app.reservaCommands.aprobar(new GestionarReservaCommand(rita.getId(), r3.getId())));

        titulo("5. Validaciones y permisos");
        intentar(() -> app.reservaCommands.crear(new CrearReservaCommand(ana.getId(), sala.getId(), d.withHour(12), d.withHour(10), "Fechas invertidas")));
        app.recursoCommands.cambiarEstado(admin, sala.getId(), EstadoRecurso.MANTENIMIENTO);
        intentar(() -> app.reservaCommands.crear(new CrearReservaCommand(ana.getId(), sala.getId(), d.withHour(14), d.withHour(15), "Recurso en mantenimiento")));
        intentar(() -> app.reservaCommands.aprobar(new GestionarReservaCommand(ana.getId(), r2.getId())));

        titulo("6. Rechazo, cancelación e historial");
        app.reservaCommands.rechazar(new GestionarReservaCommand(rita.getId(), r2.getId()));
        app.reservaCommands.cancelar(new GestionarReservaCommand(luis.getId(), r3.getId()));
        intentar(() -> app.reservaCommands.aprobar(new GestionarReservaCommand(rita.getId(), r3.getId())));
        app.reservaQueries.consultarHistorial(admin, r3.getId()).forEach(System.out::println);

        titulo("7. Notificaciones de Luis");
        app.notificacionQueries.consultarPorUsuario(luis.getId(), luis.getId()).forEach(System.out::println);

        titulo("8. Reportes");
        System.out.println("Por estado:         " + app.reportes.reservasPorEstado(admin));
        System.out.println("Por usuario:        " + app.reportes.reservasPorUsuario(admin));
        System.out.println("Utilización (horas):" + app.reportes.utilizacionDeRecursos(admin));
        System.out.println("Más solicitados:    " + app.reportes.recursosMasSolicitados(admin));
    }

    private static void titulo(String t) { System.out.println("\n=== " + t + " ==="); }

    private static void intentar(Runnable accion) {
        try {
            accion.run();
            System.out.println("(!) La operación no fue rechazada");
        } catch (ReglaNegocioException | AccesoDenegadoException e) {
            System.out.println("RECHAZADO -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
