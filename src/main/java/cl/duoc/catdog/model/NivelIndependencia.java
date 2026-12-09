package cl.duoc.catdog.model;

public enum NivelIndependencia {

    INDEPENDIENTE("Independiente"), REGALON("Regalón");

    private final String etiqueta;

    NivelIndependencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
