package com.reservas;

import static org.junit.jupiter.api.Assertions.*;

import com.reservas.application.command.*;
import com.reservas.config.Contenedor;
import com.reservas.domain.*;
import com.reservas.domain.exception.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Las 10 pruebas obligatorias del enunciado (P-01 a P-10) más escenarios de calidad. */
class PruebasObligatoriasTest {
    Contenedor app;
    Long admin, ana, luis, rita, lab;
    final LocalDateTime dia = LocalDateTime.of(2026, 12, 1, 0, 0);

    @BeforeEach
    void preparar() {
        app = new Contenedor();
        admin = app.adminInicialId;
        ana = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Ana", "ana@org.com", Rol.SOLICITANTE)).getId();
        luis = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Luis", "luis@org.com", Rol.SOLICITANTE)).getId();
        rita = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Rita", "rita@org.com", Rol.RESPONSABLE)).getId();
        lab = app.recursoCommands.registrar(new RegistrarRecursoCommand(admin, "Laboratorio 1", TipoRecurso.LABORATORIO, "", "B")).getId();
    }

    private Reserva crear(Long usuario, int desde, int hasta) {
        return app.reservaCommands.crear(new CrearReservaCommand(usuario, lab, dia.withHour(desde), dia.withHour(hasta), "motivo"));
    }
    private Reserva aprobar(Long reservaId) { return app.reservaCommands.aprobar(new GestionarReservaCommand(rita, reservaId)); }

    @Test @DisplayName("P-01 Registrar correctamente un usuario")
    void p01() {
        Usuario u = app.usuarioCommands.registrar(new RegistrarUsuarioCommand(admin, "Nuevo", "nuevo@org.com", Rol.SOLICITANTE));
        assertNotNull(u.getId());
        assertEquals(5, app.usuarioQueries.consultarUsuarios(admin).size());
    }

    @Test @DisplayName("P-02 Registrar un recurso")
    void p02() {
        Recurso r = app.recursoCommands.registrar(new RegistrarRecursoCommand(admin, "Auditorio", TipoRecurso.AUDITORIO, "", "P1"));
        assertEquals(EstadoRecurso.DISPONIBLE, r.getEstado());
        assertTrue(app.recursoQueries.consultarRecursosDisponibles(ana).contains(r));
    }

    @Test @DisplayName("P-03 Crear una reserva válida")
    void p03() {
        Reserva r = crear(ana, 8, 10);
        assertEquals(EstadoReserva.PENDIENTE, r.getEstado());
        assertEquals(1, app.reservaQueries.consultarPorUsuario(ana, ana).size());
    }

    @Test @DisplayName("P-04 Fecha final anterior a la inicial")
    void p04() {
        assertThrows(ReglaNegocioException.class, () -> crear(ana, 10, 8));
    }

    @Test @DisplayName("P-05 Aprobar una reserva disponible")
    void p05() {
        Reserva r = crear(ana, 8, 10);
        assertEquals(EstadoReserva.APROBADA, aprobar(r.getId()).getEstado());
    }

    @Test @DisplayName("P-06 Aprobar una reserva con conflicto de horario")
    void p06() {
        aprobar(crear(ana, 8, 10).getId());
        Reserva solapada = crear(luis, 9, 11);
        assertThrows(ConflictoHorarioException.class, () -> aprobar(solapada.getId()));
        assertEquals(EstadoReserva.PENDIENTE, solapada.getEstado());
    }

    @Test @DisplayName("P-06b Reservas consecutivas (termina 10, empieza 10) no chocan")
    void p06b() {
        aprobar(crear(ana, 8, 10).getId());
        assertEquals(EstadoReserva.APROBADA, aprobar(crear(luis, 10, 12).getId()).getEstado());
    }

    @Test @DisplayName("P-07 Reservar un recurso en mantenimiento")
    void p07() {
        app.recursoCommands.cambiarEstado(admin, lab, EstadoRecurso.MANTENIMIENTO);
        assertThrows(ReglaNegocioException.class, () -> crear(ana, 8, 10));
    }

    @Test @DisplayName("P-07b Aprobar si el recurso pasó a mantenimiento después de la solicitud")
    void p07b() {
        Reserva r = crear(ana, 8, 10);
        app.recursoCommands.cambiarEstado(admin, lab, EstadoRecurso.MANTENIMIENTO);
        assertThrows(ReglaNegocioException.class, () -> aprobar(r.getId()));
    }

    @Test @DisplayName("P-08 Aprobar con un usuario sin permisos (seguridad)")
    void p08() {
        Reserva r = crear(ana, 8, 10);
        assertThrows(AccesoDenegadoException.class,
                () -> app.reservaCommands.aprobar(new GestionarReservaCommand(ana, r.getId())));
        assertEquals(EstadoReserva.PENDIENTE, r.getEstado());
    }

    @Test @DisplayName("P-09 Cambiar el estado y comprobar el historial (trazabilidad)")
    void p09() {
        Reserva r = crear(ana, 8, 10);
        aprobar(r.getId());
        app.reservaCommands.cancelar(new GestionarReservaCommand(ana, r.getId()));
        List<HistorialReserva> h = app.reservaQueries.consultarHistorial(admin, r.getId());
        assertEquals(3, h.size());
        assertNull(h.get(0).getEstadoAnterior());
        assertEquals(EstadoReserva.APROBADA, h.get(1).getEstadoNuevo());
        assertEquals(EstadoReserva.CANCELADA, h.get(2).getEstadoNuevo());
    }

    @Test @DisplayName("P-10 Generar un reporte con información registrada")
    void p10() {
        aprobar(crear(ana, 8, 10).getId());
        crear(luis, 9, 11);
        assertEquals(1L, app.reportes.reservasPorEstado(admin).get(EstadoReserva.APROBADA));
        assertEquals(1L, app.reportes.reservasPorEstado(admin).get(EstadoReserva.PENDIENTE));
        assertEquals(2.0, app.reportes.utilizacionDeRecursos(admin).get("Laboratorio 1"));
        assertEquals(2L, app.reportes.recursosMasSolicitados(admin).get("Laboratorio 1"));
        assertEquals(1L, app.reportes.reservasPorUsuario(admin).get("Ana"));
    }

    // ---- Escenarios adicionales ----
    @Test @DisplayName("RN-07 Una reserva cancelada no puede aprobarse")
    void canceladaNoSeAprueba() {
        Reserva r = crear(ana, 8, 10);
        app.reservaCommands.cancelar(new GestionarReservaCommand(ana, r.getId()));
        assertThrows(ReglaNegocioException.class, () -> aprobar(r.getId()));
    }

    @Test @DisplayName("RN-09 Se genera notificación al aprobar, rechazar y cancelar")
    void notificaciones() {
        Reserva a = crear(ana, 8, 10), b = crear(ana, 9, 11), c = crear(ana, 12, 13);
        aprobar(a.getId());
        app.reservaCommands.rechazar(new GestionarReservaCommand(rita, b.getId()));
        app.reservaCommands.cancelar(new GestionarReservaCommand(ana, c.getId()));
        assertEquals(3, app.notificacionQueries.consultarPorUsuario(ana, ana).size());
    }

    @Test @DisplayName("RN-06 Un solicitante no puede ver las reservas de otro")
    void soloVeLasPropias() {
        crear(luis, 8, 10);
        assertThrows(AccesoDenegadoException.class, () -> app.reservaQueries.consultarPorUsuario(ana, luis));
    }

    @Test @DisplayName("Un solicitante no puede cancelar reservas ajenas")
    void noCancelaAjenas() {
        Reserva r = crear(luis, 8, 10);
        assertThrows(AccesoDenegadoException.class,
                () -> app.reservaCommands.cancelar(new GestionarReservaCommand(ana, r.getId())));
    }
}
