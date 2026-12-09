package cl.duoc.catdog.model;

public enum NivelEnergia {

    BAJO("Bajo"), MEDIO("Medio"), ALTO("Alto");

    private final String etiqueta;

    NivelEnergia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
