package cl.duoc.catdog.model;

import cl.duoc.catdog.dao.ValidacionException;

public class Gato extends Mascota implements Vacunable {

    private static final double COSTO_BASE = 15000;
    private static final double ADICIONAL_PELO_LARGO = 4000;

    private NivelIndependencia nivelIndependencia;
    private TipoPelo tipoPelo;

    public Gato(String codigoFicha, String nombre, int edad, double peso, EstadoAtencion estado, Propietario propietario, NivelIndependencia nivelIndependencia, TipoPelo tipoPelo) throws ValidacionException {
        super(codigoFicha, nombre, edad, peso, estado, propietario);
        setNivelIndependencia(nivelIndependencia);
        setTipoPelo(tipoPelo);
    }

    public NivelIndependencia getNivelIndependencia() {
        return nivelIndependencia;
    }

    public void setNivelIndependencia(NivelIndependencia nivelIndependencia) {
        if (nivelIndependencia == null) {
            throw new ValidacionException("Seleccione el nivel de independencia del gato.");
        }
        this.nivelIndependencia = nivelIndependencia;
    }

    public TipoPelo getTipoPelo() {
        return tipoPelo;
    }

    public void setTipoPelo(TipoPelo tipoPelo) {
        if (tipoPelo == null) {
            throw new ValidacionException("Seleccione el tipo de pelo del gato.");
        }
        this.tipoPelo = tipoPelo;
    }

    @Override
    public double calcularCosto() {
        return tipoPelo == tipoPelo.LARGO ? COSTO_BASE + ADICIONAL_PELO_LARGO : COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Gato";
    }

    @Override
    public String aplicarVacuna() {
        return "Se aplicó la vacuna triple felina a " + getNombre() + ".";
    }
}
