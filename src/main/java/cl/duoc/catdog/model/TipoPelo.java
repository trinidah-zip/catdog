package cl.duoc.catdog.model;

public enum TipoPelo {

    CORTO("Corto"), LARGO("Largo");

    private final String etiqueta;

    TipoPelo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
