package cl.duoc.catdog.model;

public enum EstadoAtencion {

    REGISTRADO("Registrado", "fila-registrada"),
    EN_ATENCION("En atención", "fila-en-atención"),
    DADO_DE_ALTA("Dado de alta", "fila-dado-de-alta");

    private final String etiqueta;
    private final String claseCss;

    EstadoAtencion(String etiqueta, String claseCss) {

        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public String getClaseCss() {
        return claseCss;
    }

    public static EstadoAtencion primero() {
        return values()[0];
    }

    public EstadoAtencion siguiente() {
        return esUltimo() ? null : values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
