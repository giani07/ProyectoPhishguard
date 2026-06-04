package service;

import enums.EstadoAlerta;
import enums.EstadoIncidente;
import enums.NivelRiesgo;
import model.Alerta;
import model.Incidente;
import model.Reporte;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Reporte básico (sin persistencia).
 */
public class ReporteService {

    private int seq = 1;

    private final AlertaService alertaService;
    private final IncidenteService incidenteService;

    public ReporteService(AlertaService alertaService, IncidenteService incidenteService) {
        this.alertaService = Objects.requireNonNull(alertaService);
        this.incidenteService = Objects.requireNonNull(incidenteService);
    }

    public Reporte generarReporte() {
        List<Alerta> alertas = alertaService.listarTodas();
        List<Incidente> incidentes = incidenteService.listarTodos();

        int totalAlertas = alertas.size();
        int incidentesCriticos = (int) incidentes.stream().filter(i -> i.getSeveridad() == NivelRiesgo.CRITICO).count();

        Map<NivelRiesgo, Long> porRiesgo = alertas.stream()
                .collect(Collectors.groupingBy(Alerta::getNivelRiesgo, () -> new EnumMap<>(NivelRiesgo.class), Collectors.counting()));

        Map<EstadoAlerta, Long> porEstadoAlerta = alertas.stream()
                .collect(Collectors.groupingBy(Alerta::getEstado, () -> new EnumMap<>(EstadoAlerta.class), Collectors.counting()));

        Map<EstadoIncidente, Long> porEstadoInc = incidentes.stream()
                .collect(Collectors.groupingBy(Incidente::getEstado, () -> new EnumMap<>(EstadoIncidente.class), Collectors.counting()));

        String stats = construirStats(totalAlertas, incidentes.size(), incidentesCriticos, porRiesgo, porEstadoAlerta, porEstadoInc);

        Reporte r = new Reporte(0, LocalDateTime.now(), totalAlertas, incidentesCriticos, stats);
        r.setIdReporte(seq++);
        return r;
    }

    private String construirStats(int totalAlertas, int totalIncidentes, int incidentesCriticos,
                                  Map<NivelRiesgo, Long> porRiesgo,
                                  Map<EstadoAlerta, Long> porEstadoAlerta,
                                  Map<EstadoIncidente, Long> porEstadoInc) {

        StringBuilder sb = new StringBuilder();
        sb.append("=== PHISHGUARD - Reporte de Seguridad ===\n");
        sb.append("Total alertas: ").append(totalAlertas).append("\n");
        sb.append("Total incidentes: ").append(totalIncidentes).append("\n");
        sb.append("Incidentes críticos: ").append(incidentesCriticos).append("\n\n");

        sb.append("Alertas por nivel de riesgo:\n");
        for (NivelRiesgo n : NivelRiesgo.values()) {
            sb.append(" - ").append(n).append(": ").append(porRiesgo.getOrDefault(n, 0L)).append("\n");
        }
        sb.append("\nAlertas por estado:\n");
        for (EstadoAlerta e : EstadoAlerta.values()) {
            sb.append(" - ").append(e).append(": ").append(porEstadoAlerta.getOrDefault(e, 0L)).append("\n");
        }
        sb.append("\nIncidentes por estado:\n");
        for (EstadoIncidente e : EstadoIncidente.values()) {
            sb.append(" - ").append(e).append(": ").append(porEstadoInc.getOrDefault(e, 0L)).append("\n");
        }

        return sb.toString();
    }
}