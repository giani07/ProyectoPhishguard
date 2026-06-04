package model;

import enums.Rol;
import service.AlertaService;
import service.CorreoService;
import service.ReporteService;

import java.util.Objects;

public class Usuario {
    private final int idUsuario;
    private String nombre;
    private String correo;
    private Rol rol;

    public Usuario(int idUsuario, String nombre, String correo, Rol rol) {
        this.idUsuario = idUsuario;
        this.nombre = Objects.requireNonNull(nombre);
        this.correo = Objects.requireNonNull(correo);
        this.rol = Objects.requireNonNull(rol);
    }

    public int getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public Rol getRol() { return rol; }

    public void setNombre(String nombre) { this.nombre = Objects.requireNonNull(nombre); }
    public void setCorreo(String correo) { this.correo = Objects.requireNonNull(correo); }
    public void setRol(Rol rol) { this.rol = Objects.requireNonNull(rol); }

    // Métodos del UML (delegan a servicios para mantener el modelo liviano)
    public void registrarCorreo(CorreoSospechoso correo, CorreoService correoService) {
        correoService.crear(correo);
    }

    public java.util.List<Alerta> consultarAlertas(AlertaService alertaService) {
        return alertaService.listarTodas();
    }

    public Reporte generarReporte(ReporteService reporteService) {
        return reporteService.generarReporte();
    }

    @Override
    public String toString() {
        return "Usuario{id=" + idUsuario + ", nombre='" + nombre + "', correo='" + correo + "', rol=" + rol + "}";
    }
}
