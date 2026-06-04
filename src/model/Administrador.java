package model;

import enums.Rol;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Administrador extends Usuario {
    private final List<String> permisos = new ArrayList<>();

    public Administrador(int idUsuario, String nombre, String correo) {
        super(idUsuario, nombre, correo, Rol.ADMINISTRADOR);
    }

    public List<String> getPermisos() {
        return permisos;
    }

    public void agregarPermiso(String permiso) {
        permisos.add(Objects.requireNonNull(permiso));
    }

    // UML
    public void gestionarUsuarios() {
        // En un proyecto universitario sin persistencia, se deja como punto de extensión.
        // Podría conectarse a un UserService si se requiere.
    }

    public void configurarSistema() {
        // Punto de extensión: cargar patrones, dominios sospechosos, etc.
    }
}
