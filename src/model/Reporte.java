package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Reporte {
    private int idReporte; // asignado por servicio
    private LocalDateTime fechaGeneracion;
    private int totalAlertas;
    private int incidentesCriticos;
    private String estadisticas;

    public Reporte(int idReporte, LocalDateTime fechaGeneracion, int totalAlertas, int incidentesCriticos, String estadisticas) {
        this.idReporte = idReporte;
        this.fechaGeneracion = Objects.requireNonNull(fechaGeneracion);
        this.totalAlertas = totalAlertas;
        this.incidentesCriticos = incidentesCriticos;
        this.estadisticas = Objects.requireNonNull(estadisticas);
    }

    public int getIdReporte() { return idReporte; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public int getTotalAlertas() { return totalAlertas; }
    public int getIncidentesCriticos() { return incidentesCriticos; }
    public String getEstadisticas() { return estadisticas; }

    public void setIdReporte(int idReporte) { this.idReporte = idReporte; }

    // UML
    public void generarReporte() { }

    // UML
    public void mostrarEstadisticas() {
        System.out.println(estadisticas);
    }

    // UML
    public void exportarReporte(String formato) {
        // Simulación: en un real, escribir archivo. Aquí solo imprime.
        System.out.println("Exportación simulada (" + formato + "):\n" + estadisticas);
    }

    @Override
    public String toString() {
        return "Reporte{id=" + idReporte +
                ", fecha=" + fechaGeneracion +
                ", totalAlertas=" + totalAlertas +
                ", incidentesCriticos=" + incidentesCriticos +
                "}\n" + estadisticas;
    }
}