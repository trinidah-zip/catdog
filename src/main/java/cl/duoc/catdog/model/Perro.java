package cl.duoc.catdog.model;

import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.util.Validador;

public class Perro extends Mascota implements Vacunable {

    private static final double COSTO_BASE = 20000;
    private static final double ADICIONAL_ENERGIA_ALTA = 5000;

    private NivelEnergia nivelEnergia;
    private String raza;

    public Perro(String codigoFicha, String nombre, int edad, double peso, EstadoAtencion estado, Propetario propetario, NivelEnergia nivelEnergia, String raza) throws ValidacionException {
       super(codigoFicha, nombre, edad, peso, estado, propetario);
       setNivelEnergia(nivelEnergia);
       setRaza(raza);
    }

    public NivelEnergia getNivelEnergia() {
        return nivelEnergia;
    }

    public void setNivelEnergia(NivelEnergia nivelEnergia) throws ValidacionException {
        if (nivelEnergia == null) {
            throw new ValidacionException("Seleccione el nivel de energía del perro.");
        }
        this.nivelEnergia = nivelEnergia;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) throws ValidacionException {
        this.raza = Validador.validarRaza(raza, "La raza");
    }
}
