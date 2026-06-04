package model;

import enums.EstadoIncidente;
import enums.NivelRiesgo;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Objects;

public class Incidente {
    private int idIncidente; // asignado por servicio
    private String tipoAtaque;
    private NivelRiesgo severidad;
    private EstadoIncidente estado;
    private LocalDateTime fecha;

    // UML: composición 0..* RespuestaIncidente
    // LinkedList obligatorio: historial de respuestas dentro del incidente.
    private final LinkedList<RespuestaIncidente> respuestas = new LinkedList<>();

    // trazabilidad: alerta origen
    private final int idAlertaOrigen;

    public Incidente(int idIncidente, int idAlertaOrigen, String tipoAtaque, NivelRiesgo severidad, EstadoIncidente estado, LocalDateTime fecha) {
        this.idIncidente = idIncidente;
        this.idAlertaOrigen = idAlertaOrigen;
        this.tipoAtaque = Objects.requireNonNull(tipoAtaque);
        this.severidad = Objects.requireNonNull(severidad);
        this.estado = Objects.requireNonNull(estado);
        this.fecha = Objects.requireNonNull(fecha);
    }

    public int getIdIncidente() { return idIncidente; }
    public int getIdAlertaOrigen() { return idAlertaOrigen; }
    public String getTipoAtaque() { return tipoAtaque; }
    public NivelRiesgo getSeveridad() { return severidad; }
    public EstadoIncidente getEstado() { return estado; }
    public LocalDateTime getFecha() { return fecha; }
    public LinkedList<RespuestaIncidente> getRespuestas() { return respuestas; }

    public void setIdIncidente(int idIncidente) { this.idIncidente = idIncidente; }
    public void setTipoAtaque(String tipoAtaque) { this.tipoAtaque = Objects.requireNonNull(tipoAtaque); }
    public void setSeveridad(NivelRiesgo severidad) { this.severidad = Objects.requireNonNull(severidad); }

    // UML
    public void registrarIncidente(Alerta alerta) {
        // En esta implementación se crea desde IncidenteService.
    }

    // UML
    public void actualizarEstado(EstadoIncidente estado) {
        this.estado = Objects.requireNonNull(estado);
    }

    // UML
    public void cerrarIncidente() {
        this.estado = EstadoIncidente.CERRADO;
    }

    public void agregarRespuesta(RespuestaIncidente respuesta) {
        respuestas.add(Objects.requireNonNull(respuesta));
    }

    @Override
    public String toString() {
        return "Incidente{id=" + idIncidente +
                ", alertaOrigen=" + idAlertaOrigen +
                ", tipo='" + tipoAtaque + '\'' +
                ", severidad=" + severidad +
                ", estado=" + estado +
                ", fecha=" + fecha +
                ", respuestas=" + respuestas.size() +
                "}";
    }
}
