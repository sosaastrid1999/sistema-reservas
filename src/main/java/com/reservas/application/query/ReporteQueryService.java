package com.reservas.application.query;

import com.reservas.application.security.Operacion;
import com.reservas.application.security.PoliticaPermisos;
import com.reservas.domain.EstadoReserva;
import com.reservas.domain.Reserva;
import com.reservas.repository.ReservaRepository;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Consulta: GenerarReporteReservas. Los 4 reportes se calculan con los datos registrados (RN-10). */
public class ReporteQueryService {
    private final ReservaRepository reservas;
    private final PoliticaPermisos permisos;

    public ReporteQueryService(ReservaRepository reservas, PoliticaPermisos permisos) {
        this.reservas = reservas;
        this.permisos = permisos;
    }

    /** Reporte 1: cantidad de reservas por estado (incluye estados en cero). */
    public Map<EstadoReserva, Long> reservasPorEstado(Long actorId) {
        permisos.autorizar(actorId, Operacion.VER_REPORTES);
        Map<EstadoReserva, Long> r = new EnumMap<>(EstadoReserva.class);
        for (EstadoReserva e : EstadoReserva.values()) r.put(e, 0L);
        reservas.findAll().forEach(x -> r.merge(x.getEstado(), 1L, Long::sum));
        return r;
    }

    /** Reporte 2: reservas realizadas por usuario. */
    public Map<String, Long> reservasPorUsuario(Long actorId) {
        permisos.autorizar(actorId, Operacion.VER_REPORTES);
        return contar(reservas.findAll(), x -> x.getUsuario().getNombre());
    }

    /** Reporte 3: utilización = horas de reservas APROBADAS y FINALIZADAS por recurso. */
    public Map<String, Double> utilizacionDeRecursos(Long actorId) {
        permisos.autorizar(actorId, Operacion.VER_REPORTES);
        Map<String, Double> r = new LinkedHashMap<>();
        reservas.findAll().stream()
                .filter(x -> x.getEstado() == EstadoReserva.APROBADA || x.getEstado() == EstadoReserva.FINALIZADA)
                .forEach(x -> r.merge(x.getRecurso().getNombre(), x.duracionHoras(), Double::sum));
        return r;
    }

    /** Reporte 4: recursos más solicitados (todas las solicitudes), de mayor a menor. */
    public Map<String, Long> recursosMasSolicitados(Long actorId) {
        permisos.autorizar(actorId, Operacion.VER_REPORTES);
        return contar(reservas.findAll(), x -> x.getRecurso().getNombre());
    }

    private Map<String, Long> contar(List<Reserva> lista, Function<Reserva, String> clave) {
        return lista.stream().collect(Collectors.groupingBy(clave, Collectors.counting())).entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }
}
