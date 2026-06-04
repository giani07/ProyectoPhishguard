package service;

import enums.EstadoAlerta;
import enums.NivelRiesgo;
import model.Alerta;

import java.util.*;

/**
 * Módulo 2 (CRUD alertas).
 * Usa LinkedList como historial y PriorityQueue para priorización (vía GestorPrioridades).
 */
public class AlertaService {

    // LinkedList obligatorio: historial completo de alertas (auditoría).
    private final LinkedList<Alerta> historial = new LinkedList<>();
    private final Map<Integer, Alerta> porId = new HashMap<>();
    private int seq = 1;

    private final GestorPrioridades gestor;

    public AlertaService(GestorPrioridades gestor) {
        this.gestor = Objects.requireNonNull(gestor);
    }

    public Alerta crear(Alerta alerta) {
        Objects.requireNonNull(alerta);
        alerta.setIdAlerta(seq++);
        porId.put(alerta.getIdAlerta(), alerta);
        historial.add(alerta);

        // Requerimiento: priorización por severidad usando PriorityQueue.
        gestor.priorizarAmenaza(alerta);

        return alerta;
    }

    public Alerta buscarPorId(int id) {
        return porId.get(id);
    }

    public List<Alerta> listarTodas() {
        return new ArrayList<>(historial);
    }

    public boolean actualizarRiesgo(int idAlerta, NivelRiesgo nuevo) {
        Alerta a = porId.get(idAlerta);
        if (a == null) return false;

        a.setNivelRiesgo(nuevo);

        // Importante: PriorityQueue no se reordena sola si el elemento muta.
        // Reinsertar si aún está pendiente (simple, para entrega universitaria).
        gestor.getColaPrioridad().remove(a);
        if (a.getEstado() != EstadoAlerta.RESUELTA) {
            gestor.priorizarAmenaza(a);
        }
        return true;
    }

    public boolean actualizarEstado(int idAlerta, EstadoAlerta estado) {
        Alerta a = porId.get(idAlerta);
        if (a == null) return false;
        a.actualizarEstado(estado);

        gestor.getColaPrioridad().remove(a);
        if (estado != EstadoAlerta.RESUELTA) {
            gestor.priorizarAmenaza(a);
        }
        return true;
    }

    // Eliminar alertas resueltas (CRUD requerido)
    public boolean eliminarSiResuelta(int idAlerta) {
        Alerta a = porId.get(idAlerta);
        if (a == null) return false;
        if (a.getEstado() != EstadoAlerta.RESUELTA) return false;

        porId.remove(idAlerta);
        historial.removeIf(x -> x.getIdAlerta() == idAlerta);
        gestor.getColaPrioridad().remove(a);
        return true;
    }

    public int total() { return historial.size(); }
}