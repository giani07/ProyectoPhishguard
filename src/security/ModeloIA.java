package security;

import model.CorreoSospechoso;

public interface ModeloIA {
    // Devuelve un puntaje [0..100] de sospecha (simulado).
    int score(CorreoSospechoso correo);
}