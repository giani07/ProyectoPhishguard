package security;

import model.CorreoSospechoso;

import java.util.Locale;

public class ModeloHeuristico implements ModeloIA {

    @Override
    public int score(CorreoSospechoso correo) {
        // Heurística simple (sin frameworks):
        // + señales típicas: urgencia, credenciales, enlaces, premios, etc.
        String asunto = correo.getAsunto().toLowerCase(Locale.ROOT);
        String contenido = correo.getContenido().toLowerCase(Locale.ROOT);

        int score = 0;

        if (asunto.contains("urgente") || asunto.contains("inmediato") || asunto.contains("suspend")) score += 20;
        if (contenido.contains("verifica tu cuenta") || contenido.contains("restablecer contraseña")) score += 25;
        if (contenido.contains("haz clic") || contenido.contains("click")) score += 10;
        if (contenido.contains("premio") || contenido.contains("ganador") || contenido.contains("regalo")) score += 15;
        if (contenido.contains("banco") || contenido.contains("paypal") || contenido.contains("microsoft")) score += 10;

        // URLs elevan sospecha
        if (correo.getUrl() != null && !correo.getUrl().isBlank()) score += 10;
        if (!correo.extraerURLs().isEmpty()) score += 10;

        // acota
        return Math.max(0, Math.min(100, score));
    }
}