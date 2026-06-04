package model;

import enums.EstadoAlerta;
import enums.NivelRiesgo;

import java.time.LocalDateTime;
import java.util.Objects;

public class Alerta {
    private int idAlerta; // asignado por servicio
    private NivelRiesgo nivelRiesgo;
    private String descripcion;
    private LocalDateTime fecha;
    private EstadoAlerta estado;

    // vínculo útil (no explícito en atributos UML, pero coherente con relaciones)
    private final int idCorreoOrigen;

    public Alerta(int idAlerta, int idCorreoOrigen, NivelRiesgo nivelRiesgo, String descripcion, LocalDateTime fecha, EstadoAlerta estado) {
        this.idAlerta = idAlerta;
        this.idCorreoOrigen = idCorreoOrigen;
        this.nivelRiesgo = Objects.requireNonNull(nivelRiesgo);
        this.descripcion = Objects.requireNonNull(descripcion);
        this.fecha = Objects.requireNonNull(fecha);
        this.estado = Objects.requireNonNull(estado);
    }

    public int getIdAlerta() { return idAlerta; }
    public int getIdCorreoOrigen() { return idCorreoOrigen; }
    public NivelRiesgo getNivelRiesgo() { return nivelRiesgo; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoAlerta getEstado() { return estado; }

    public void setIdAlerta(int idAlerta) { this.idAlerta = idAlerta; }
    public void setNivelRiesgo(NivelRiesgo nivelRiesgo) { this.nivelRiesgo = Objects.requireNonNull(nivelRiesgo); }
    public void setDescripcion(String descripcion) { this.descripcion = Objects.requireNonNull(descripcion); }
    public void setFecha(LocalDateTime fecha) { this.fecha = Objects.requireNonNull(fecha); }

    // UML
    public void generarAlerta() {
        // En esta implementación, la alerta se “genera” al ser creada por DetectorPhishing/AlertaService.
    }

    // UML
    public void actualizarEstado(EstadoAlerta estado) {
        this.estado = Objects.requireNonNull(estado);
    }

    @Override
    public String toString() {
        return "Alerta{id=" + idAlerta +
                ", correoOrigen=" + idCorreoOrigen +
                ", riesgo=" + nivelRiesgo +
                ", estado=" + estado +
                ", fecha=" + fecha +
                ", desc='" + descripcion + '\'' +
                "}";
    }
}
