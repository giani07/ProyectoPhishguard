package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CorreoSospechoso {
    private int idCorreo; // asignado por servicio
    private String remitente;
    private String asunto;
    private String url;
    private String contenido;
    private LocalDateTime fechaRecepcion;

    public CorreoSospechoso(int idCorreo, String remitente, String asunto, String url, String contenido, LocalDateTime fechaRecepcion) {
        this.idCorreo = idCorreo;
        this.remitente = Objects.requireNonNull(remitente);
        this.asunto = Objects.requireNonNull(asunto);
        this.url = url; // puede ser null
        this.contenido = Objects.requireNonNull(contenido);
        this.fechaRecepcion = Objects.requireNonNull(fechaRecepcion);
    }

    public int getIdCorreo() { return idCorreo; }
    public String getRemitente() { return remitente; }
    public String getAsunto() { return asunto; }
    public String getUrl() { return url; }
    public String getContenido() { return contenido; }
    public LocalDateTime getFechaRecepcion() { return fechaRecepcion; }

    public void setIdCorreo(int idCorreo) { this.idCorreo = idCorreo; }
    public void setRemitente(String remitente) { this.remitente = Objects.requireNonNull(remitente); }
    public void setAsunto(String asunto) { this.asunto = Objects.requireNonNull(asunto); }
    public void setUrl(String url) { this.url = url; }
    public void setContenido(String contenido) { this.contenido = Objects.requireNonNull(contenido); }
    public void setFechaRecepcion(LocalDateTime fechaRecepcion) { this.fechaRecepcion = Objects.requireNonNull(fechaRecepcion); }

    // UML
    public void analizarContenido() {
        // Método de dominio simple (realmente lo hace DetectorPhishing).
        // Se deja para respetar UML y como punto de extensión.
    }

    // UML
    public List<String> extraerURLs() {
        // Extracción básica: busca tokens con http/https.
        List<String> urls = new ArrayList<>();
        String text = (contenido + " " + (url == null ? "" : url));
        for (String token : text.split("\\s+")) {
            if (token.startsWith("http://") || token.startsWith("https://")) {
                urls.add(token.replaceAll("[),.;]$", ""));
            }
        }
        return urls;
    }

    @Override
    public String toString() {
        return "CorreoSospechoso{id=" + idCorreo +
                ", remitente='" + remitente + '\'' +
                ", asunto='" + asunto + '\'' +
                ", url='" + url + '\'' +
                ", fecha=" + fechaRecepcion + "}";
    }
}