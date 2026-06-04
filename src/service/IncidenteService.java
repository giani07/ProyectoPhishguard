package service;

import enums.EstadoIncidente;
import enums.NivelRiesgo;
import model.Alerta;
import model.Incidente;
import model.RespuestaIncidente;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Módulo 3 (CRUD incidentes + respuestas).
 * LinkedList obligatorio para historial de incidentes.
 */
public class IncidenteService {

    // LinkedList obligatorio: historial de incidentes.
    private final LinkedList<Incidente> historial = new LinkedList<>();
    private final Map<Integer, Incidente> porId = new HashMap<>();
    private int seqInc = 1;
    private int seqResp = 1;

    public Incidente crearDesdeAlerta(Alerta alerta) {
        Objects.requireNonNull(alerta);

        String tipo = "PHISHING";
        NivelRiesgo sev = alerta.getNivelRiesgo();

        Incidente inc = new Incidente(0, alerta.getIdAlerta(), tipo, sev, EstadoIncidente.ABIERTO, LocalDateTime.now());
        inc.setIdIncidente(seqInc++);

        porId.put(inc.getIdIncidente(), inc);
        historial.add(inc);
        return inc;
    }

    public Incidente buscarPorId(int id) {
        return porId.get(id);
    }

    public List<Incidente> listarTodos() {
        return new ArrayList<>(historial);
    }

    public boolean actualizarEstado(int idIncidente, EstadoIncidente estado) {
        Incidente inc = porId.get(idIncidente);
        if (inc == null) return false;
        inc.actualizarEstado(estado);
        return true;
    }

    public boolean cerrar(int idIncidente) {
        Incidente inc = porId.get(idIncidente);
        if (inc == null) return false;
        inc.cerrarIncidente();
        return true;
    }

    public RespuestaIncidente agregarRespuesta(int idIncidente, String accion, String descripcion) {
        Incidente inc = porId.get(idIncidente);
        if (inc == null) return null;

        RespuestaIncidente r = new RespuestaIncidente(0, accion, descripcion, LocalDateTime.now());
        r.setIdRespuesta(seqResp++);
        inc.agregarRespuesta(r);
        return r;
    }

    // Eliminar registros antiguos (CRUD requerido) - por cantidad o por fecha.
    public int eliminarMasAntiguos(int cantidad) {
        if (cantidad <= 0) return 0;
        int removed = 0;
        while (!historial.isEmpty() && removed < cantidad) {
            Incidente inc = historial.removeFirst();
            porId.remove(inc.getIdIncidente());
            removed++;
        }
        return removed;
    }

    public long contarCriticos() {
        return historial.stream().filter(i -> i.getSeveridad() == NivelRiesgo.CRITICO).count();
    }

    public int total() { return historial.size(); }
}