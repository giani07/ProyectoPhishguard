package service;

import model.CorreoSospechoso;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Módulo 1 (CRUD correos).
 * Mantiene un historial simple en memoria y permite eliminar falsos positivos.
 */
public class CorreoService {

    // LinkedList obligatorio: historial de correos registrados (orden de inserción / auditoría).
    private final LinkedList<CorreoSospechoso> historial = new LinkedList<>();

    // Acceso por id para CRUD eficiente (no rompe requisito; LinkedList se usa para historial).
    private final Map<Integer, CorreoSospechoso> porId = new HashMap<>();

    private int seq = 1;

    private final GestorPrioridades gestorPrioridades;

    public CorreoService(GestorPrioridades gestorPrioridades) {
        this.gestorPrioridades = Objects.requireNonNull(gestorPrioridades);
    }

    // Crear
    public CorreoSospechoso crear(CorreoSospechoso correo) {
        Objects.requireNonNull(correo);
        correo.setIdCorreo(seq++);
        if (correo.getFechaRecepcion() == null) {
            correo.setFechaRecepcion(LocalDateTime.now());
        }
        porId.put(correo.getIdCorreo(), correo);
        historial.add(correo);

        // Requerimiento: entra a la Queue FIFO para procesamiento posterior.
        gestorPrioridades.encolarEvento(correo);

        return correo;
    }

    // Leer
    public CorreoSospechoso buscarPorId(int id) {
        return porId.get(id);
    }

    public List<CorreoSospechoso> listarTodos() {
        return new ArrayList<>(historial);
    }

    // Actualizar (ej: editar campos del correo)
    public boolean actualizar(int id, String remitente, String asunto, String url, String contenido) {
        CorreoSospechoso c = porId.get(id);
        if (c == null) return false;
        c.setRemitente(remitente);
        c.setAsunto(asunto);
        c.setUrl(url);
        c.setContenido(contenido);
        return true;
    }

    // Eliminar falsos positivos
    public boolean eliminar(int id) {
        CorreoSospechoso c = porId.remove(id);
        if (c == null) return false;
        historial.removeIf(x -> x.getIdCorreo() == id);
        return true;
    }

    public int total() { return historial.size(); }
}