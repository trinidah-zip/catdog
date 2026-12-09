package cl.duoc.catdog.model;

import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.util.Validador;

public abstract class Mascota {

    public static final double DESCUENTO_POR_CANTIDAD = 0.10;
    private static final double RECARGO_URGENCIA = 0.20;

    private final String codigoFicha;
    private String nombre;
    private int edad;
    private double peso;
    private EstadoAtencion estado;
    private Propietario propietario;

    protected Mascota(String codigoFicha, String nombre, int edad, double peso, EstadoAtencion estado, Propetario propetario) throws ValidacionException {

        this.codigoFicha = Validador.validarCodigo(codigoFicha);
        setNombre(nombre);
        setEdad(edad);
        setPeso(peso),
        setEstado(estado);
        setPropietario(propetario);
    }

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = nombre = Validador.validarNombre(nombre, "El nombre de la mascota");
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) throws ValidacionException {
        this.edad = Validador.validarEdad(edad);
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) throws ValidacionException {
        this.peso = Validador.validarPeso(peso);
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("Debe indicar el estado de la mascota.");
        }
        this.estado = estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) throws ValidacionException {
        if (propietario == null) {
            throw new ValidacionException("Debe seleccionar un propietario o registrar uno nuevo.")
        }
        this.propietario = propietario;
    }

    public abstract double calcularCosto();

    public abstract String getTipo();

    public double calcularCosto(boolean urgencia) {
        double base = calcularCosto();
        return urgencia ? Math.round(base * (1 + recargo_urgencia)) : base;
    }

    public double getValorCalculado() {
        double base = calcularCosto();
        if (propietario != null && propietario.getCantidadMascotas() >= Propietario.minimo_para_descuento) {
            return Math.round(base * (1 - descuento_por_cantidad));
        }
        return base;
    }

    @Override
    public String toString() {
        return codigoFicha + " - " + nombre + " (" + getTipo() + ")";
    }

}
