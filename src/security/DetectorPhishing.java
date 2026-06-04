package security;

import enums.EstadoAlerta;
import enums.NivelRiesgo;
import model.Alerta;
import model.CorreoSospechoso;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DetectorPhishing {
    private final List<String> listaPatrones; // UML: List<String>
    private final ModeloIA modeloDeteccion;   // UML: ModeloIA
    private final LinkedList<String> dominiosSospechosos; // UML: LinkedList<String>

    // Estado temporal de último análisis (para respetar UML: detectarPhishing / clasificarAmenaza)
    private boolean ultimoDetectado;
    private NivelRiesgo ultimaClasificacion;
    private String ultimaExplicacion;

    private static final Pattern DOMAIN_PATTERN = Pattern.compile("https?://([^/]+)/?.*");

    public DetectorPhishing(List<String> listaPatrones, ModeloIA modeloDeteccion, LinkedList<String> dominiosSospechosos) {
        this.listaPatrones = new ArrayList<>(Objects.requireNonNull(listaPatrones));
        this.modeloDeteccion = Objects.requireNonNull(modeloDeteccion);
        this.dominiosSospechosos = Objects.requireNonNull(dominiosSospechosos);
        this.ultimoDetectado = false;
        this.ultimaClasificacion = NivelRiesgo.BAJO;
        this.ultimaExplicacion = "";
    }

    public List<String> getListaPatrones() { return Collections.unmodifiableList(listaPatrones); }
    public LinkedList<String> getDominiosSospechosos() { return dominiosSospechosos; }

    // UML
    public void analizarCorreo(CorreoSospechoso correo) {
        Objects.requireNonNull(correo);

        int score = modeloDeteccion.score(correo);
        StringBuilder exp = new StringBuilder("scoreIA=" + score);

        // patrones por texto (regex o contains)
        int hits = 0;
        String text = (correo.getAsunto() + " " + correo.getContenido()).toLowerCase(Locale.ROOT);
        for (String p : listaPatrones) {
            if (text.contains(p.toLowerCase(Locale.ROOT))) hits++;
        }
        if (hits > 0) {
            score += Math.min(30, hits * 10);
            exp.append(", patrones=").append(hits);
        }

        // dominios sospechosos
        int domainHits = 0;
        for (String u : correo.extraerURLs()) {
            String d = extraerDominio(u);
            if (d != null && dominiosSospechosos.stream().anyMatch(ds -> ds.equalsIgnoreCase(d))) {
                domainHits++;
            }
        }
        if (correo.getUrl() != null) {
            String d = extraerDominio(correo.getUrl());
            if (d != null && dominiosSospechosos.stream().anyMatch(ds -> ds.equalsIgnoreCase(d))) {
                domainHits++;
            }
        }
        if (domainHits > 0) {
            score += Math.min(40, domainHits * 20);
            exp.append(", dominiosSospechosos=").append(domainHits);
        }

        score = Math.max(0, Math.min(100, score));
        this.ultimoDetectado = score >= 45; // umbral
        this.ultimaClasificacion = mapScoreToRisk(score);
        this.ultimaExplicacion = exp.append(", scoreFinal=").append(score).toString();
    }

    // UML
    public boolean detectarPhishing() {
        return ultimoDetectado;
    }

    // UML
    public NivelRiesgo clasificarAmenaza() {
        return ultimaClasificacion;
    }

    public String getUltimaExplicacion() {
        return ultimaExplicacion;
    }

    public Alerta generarAlertaDesdeAnalisis(int idCorreo) {
        // Se crea una Alerta coherente con UML.
        String desc = "Posible phishing detectado. " + ultimaExplicacion;
        return new Alerta(0, idCorreo, ultimaClasificacion, desc, LocalDateTime.now(), EstadoAlerta.NUEVA);
    }

    private static NivelRiesgo mapScoreToRisk(int score) {
        if (score >= 85) return NivelRiesgo.CRITICO;
        if (score >= 65) return NivelRiesgo.ALTO;
        if (score >= 45) return NivelRiesgo.MEDIO;
        return NivelRiesgo.BAJO;
    }

    private static String extraerDominio(String url) {
        if (url == null) return null;
        Matcher m = DOMAIN_PATTERN.matcher(url.trim());
        if (!m.matches()) return null;
        return m.group(1).toLowerCase(Locale.ROOT);
    }
}