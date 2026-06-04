package service;

import enums.NivelRiesgo;
import model.Alerta;
import model.CorreoSospechoso;

import java.util.*;

public class GestorPrioridades {
    // Estructura obligatoria: Queue (FIFO) para procesar eventos entrantes en orden de llegada.
    private final Queue<CorreoSospechoso> colaEventos = new ArrayDeque<>();

    // Estructura obligatoria: PriorityQueue para priorizar alertas por severidad.
    private final PriorityQueue<Alerta> colaPrioridad;

    public GestorPrioridades() {
        this.colaPrioridad = new PriorityQueue<>(Comparator
                .comparing((Alerta a) -> a.getNivelRiesgo().getPeso(), Comparator.reverseOrder())
                .thenComparing(Alerta::getFecha));
    }

    public Queue<CorreoSospechoso> getColaEventos() { return colaEventos; }
    public PriorityQueue<Alerta> getColaPrioridad() { return colaPrioridad; }

    // UML
    public void encolarEvento(CorreoSospechoso correo) {
        colaEventos.add(Objects.requireNonNull(correo));
    }

    // UML
    public void priorizarAmenaza(Alerta alerta) {
        colaPrioridad.add(Objects.requireNonNull(alerta));
    }

    // UML
    public Alerta procesarSiguiente() {
        return colaPrioridad.poll();
    }

    public CorreoSospechoso tomarSiguienteCorreoFIFO() {
        return colaEventos.poll();
    }

    public int pendientesCorreos() { return colaEventos.size(); }
    public int pendientesAlertas() { return colaPrioridad.size(); }

    public static String ordenRiesgo() {
        return NivelRiesgo.CRITICO + " > " + NivelRiesgo.ALTO + " > " + NivelRiesgo.MEDIO + " > " + NivelRiesgo.BAJO;
    }
}