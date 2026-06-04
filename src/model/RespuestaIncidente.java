package model;

import java.time.LocalDateTime;
import java.util.Objects;

public class RespuestaIncidente {
    private int idRespuesta; // asignado por incidente/service
    private String accion;
    private String descripcion;
    private LocalDateTime fecha;

    public RespuestaIncidente(int idRespuesta, String accion, String descripcion, LocalDateTime fecha) {
        this.idRespuesta = idRespuesta;
        this.accion = Objects.requireNonNull(accion);
        this.descripcion = Objects.requireNonNull(descripcion);
        this.fecha = Objects.requireNonNull(fecha);
    }

    public int getIdRespuesta() {
        return idRespuesta;
    }

    public String getAccion() {
        return accion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setIdRespuesta(int idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    // UML (acciones típicas de mitigación)
    public void bloquearDominio(String dominio) {
        // Simulación: en un sistema real se integraría con firewall/DNS/EDR.
    }

    public void notificarUsuario(Usuario usuario) {
        // Simulación: email/SMS en sistema real.
    }

    public void registrarAccion() {
        // Ya está registrado al añadirse a un incidente.
    }
}


