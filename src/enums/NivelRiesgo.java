package enums;

public enum NivelRiesgo {
    CRITICO(4),
    ALTO(3),
    MEDIO(2),
    BAJO(1);

    private final int peso;

    NivelRiesgo(int peso) {
        this.peso = peso;
    }

    public int getPeso() {
        return peso;
    }
}