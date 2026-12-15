package cl.duoc.catdog.model;

import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.service.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Propietario {

    public static final int MINIMO_PARA_DESCUENTO = 3;

    private final String rut;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String telefono;

    private final List<Mascota> mascotas = new ArrayList<>();

    public Propietario(String rut, String nombre, String apellidoPaterno, String apellidoMaterno, String telefono) throws ValidacionException {
       this.rut = Validador.validarRut(rut);
       setNombre(nombre);
       setApellidoPaterno(apellidoPaterno);
       setApellidoMaterno(apellidoMaterno);
       setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.validarNombre(nombre, "El nombre del propietario.");
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) throws ValidacionException {
        this.apellidoPaterno = Validador.validarApellidoPaterno(apellidoPaterno, "El apellido paterno.");
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) throws ValidacionException {
        this.apellidoMaterno = Validador.validarApellidoMaterno(apellidoMaterno, "El apellido materno.");
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidoPaterno + " " + apellidoMaterno;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.validarTelefono(telefono);
    }

    public List<Mascota> getMascotas() {
        return Collections.unmodifiableList(mascotas);
    }

    public int getCantidadMascotas() {
        return  mascotas.size();
    }

    public void agregarMascota(Mascota mascota) {
        mascotas.add(mascota);
    }

    public boolean quitarMascota(String codigoFicha) {
        Iterator<Mascota> it = mascotas.iterator();
        while (it.hasNext()) {
            if (it.next().getCodigoFicha().equals(codigoFicha)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + rut + ")";
    }
}
