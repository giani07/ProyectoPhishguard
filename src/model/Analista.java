package model;

import enums.Rol;
import service.AlertaService;
import service.IncidenteService;

import java.util.Objects;

public class Analista extends Usuario {
    private String area;

    public Analista(int idUsuario, String nombre, String correo, String area) {
        super(idUsuario, nombre, correo, Rol.ANALISTA);
        this.area = Objects.requireNonNull(area);
    }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = Objects.requireNonNull(area); }

    // UML
    public void revisarAlertas(AlertaService alertaService) {
        alertaService.listarTodas().forEach(System.out::println);
    }

    public void analizarIncidentes(IncidenteService incidenteService) {
        incidenteService.listarTodos().forEach(System.out::println);
    }
}