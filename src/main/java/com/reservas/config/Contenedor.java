package com.reservas.config;

import com.reservas.application.command.RecursoCommandService;
import com.reservas.application.command.ReservaCommandService;
import com.reservas.application.command.UsuarioCommandService;
import com.reservas.application.event.PublicadorEventosReserva;
import com.reservas.application.notification.NotificacionObserver;
import com.reservas.application.query.NotificacionQueryService;
import com.reservas.application.query.RecursoQueryService;
import com.reservas.application.query.ReporteQueryService;
import com.reservas.application.query.ReservaQueryService;
import com.reservas.application.query.UsuarioQueryService;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.Rol;
import com.reservas.domain.Usuario;
import com.reservas.infrastructure.memory.HistorialRepositoryMemoria;
import com.reservas.infrastructure.memory.NotificacionRepositoryMemoria;
import com.reservas.infrastructure.memory.RecursoRepositoryMemoria;
import com.reservas.infrastructure.memory.ReservaRepositoryMemoria;
import com.reservas.infrastructure.memory.UsuarioRepositoryMemoria;
import com.reservas.repository.HistorialRepository;
import com.reservas.repository.NotificacionRepository;
import com.reservas.repository.RecursoRepository;
import com.reservas.repository.ReservaRepository;
import com.reservas.repository.UsuarioRepository;

/**
 * RAÍZ DE COMPOSICIÓN (Dependency Injection manual).
 * Es el ÚNICO lugar donde se hace "new" de implementaciones concretas. Los servicios solo reciben interfaces.
 * Para cambiar a una base de datos basta con instanciar aquí otras implementaciones de los repositorios.
 */
public class Contenedor {
    public final UsuarioCommandService usuarioCommands;
    public final RecursoCommandService recursoCommands;
    public final ReservaCommandService reservaCommands;
    public final UsuarioQueryService usuarioQueries;
    public final RecursoQueryService recursoQueries;
    public final ReservaQueryService reservaQueries;
    public final NotificacionQueryService notificacionQueries;
    public final ReporteQueryService reportes;
    /** Id del administrador inicial (semilla), necesario para registrar los primeros usuarios. */
    public final Long adminInicialId;

    public Contenedor() {
        // Infraestructura
        UsuarioRepository usuarios = new UsuarioRepositoryMemoria();
        RecursoRepository recursos = new RecursoRepositoryMemoria();
        ReservaRepository reservas = new ReservaRepositoryMemoria();
        NotificacionRepository notificaciones = new NotificacionRepositoryMemoria();
        HistorialRepository historial = new HistorialRepositoryMemoria();

        // Seguridad y eventos
        PoliticaPermisos permisos = new PoliticaPermisos(usuarios);
        PublicadorEventosReserva eventos = new PublicadorEventosReserva();
        eventos.suscribir(new NotificacionObserver(notificaciones));   // Observer suscrito

        // Servicios de comandos
        usuarioCommands = new UsuarioCommandService(usuarios, permisos);
        recursoCommands = new RecursoCommandService(recursos, permisos);
        reservaCommands = new ReservaCommandService(recursos, reservas, historial, permisos, eventos);

        // Servicios de consultas
        usuarioQueries = new UsuarioQueryService(usuarios, permisos);
        recursoQueries = new RecursoQueryService(recursos, reservas, permisos);
        reservaQueries = new ReservaQueryService(reservas, historial, permisos);
        notificacionQueries = new NotificacionQueryService(notificaciones, permisos);
        reportes = new ReporteQueryService(reservas, permisos);

        // Semilla: primer administrador
        adminInicialId = usuarios.save(new Usuario("Administrador", "admin@organizacion.com", Rol.ADMINISTRADOR)).getId();
    }
}
