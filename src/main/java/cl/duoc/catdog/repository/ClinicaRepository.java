package cl.duoc.catdog.repository;

import cl.duoc.catdog.dao.MascotaDao;
import cl.duoc.catdog.dao.PropietarioDao;
import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.model.EstadoAtencion;
import cl.duoc.catdog.model.Mascota;
import cl.duoc.catdog.model.Propietario;

import java.util.List;

public class ClinicaRepository {

    public static final int MAX_MASCOTAS_POR_PROPIETARIO = 3;
    public static final int CAPACIDAD_POR_TIPO = 5;

    private final MascotaDao mascotaDao;
    private final PropietarioDao propietarioDao;

    public ClinicaRepository(MascotaDao mascotaDao, PropietarioDao propietarioDao) {
        this.mascotaDao = mascotaDao;
        this.propietarioDao = propietarioDao;
    }

    public List<Mascota> listarMascotas() throws PersistenciaException {
        return mascotaDao.listarTodas();
    }

    public List<Propietario> listarPropietarios() throws PersistenciaException {
        return propietarioDao.listarTodos();
    }

    public void registrarMascota(Mascota mascota, boolean propietarioNuevo)
            throws ValidacionException, PersistenciaException {
        String rut = mascota.getPropietario().getRut();

        if (mascota.getEstado() != EstadoAtencion.primero()) {
            throw new ValidacionException("Una mascota nueva debe registrarse en estado "
                    + EstadoAtencion.primero() + ".");
        }
        if (mascotaDao.existeCodigo(mascota.getCodigoFicha())) {
            throw new ValidacionException("El código de ficha " + mascota.getCodigoFicha()
                    + " ya está registrado. Use otro código.");
        }
        if (propietarioNuevo && propietarioDao.existe(rut)) {
            throw new ValidacionException("Ya existe un propietario con el RUT " + rut
                    + ". Selecciónelo de la lista.");
        }
        if (!propietarioNuevo && !propietarioDao.existe(rut)) {
            throw new ValidacionException("El propietario seleccionado no existe en la base de datos.");
        }

        if (mascotaDao.contarPorPropietario(rut) >= MAX_MASCOTAS_POR_PROPIETARIO) {
            throw new ValidacionException("El propietario ya tiene " + MAX_MASCOTAS_POR_PROPIETARIO
                    + " mascotas registradas, que es el máximo permitido.");
        }

        String tipo = mascota.getTipo();
        int activas = mascotaDao.contarPorTipoExcluyendoEstado(tipo, EstadoAtencion.DADO_DE_ALTA);
        if (activas >= CAPACIDAD_POR_TIPO) {
            throw new ValidacionException("Se alcanzó la capacidad máxima de " + CAPACIDAD_POR_TIPO
                    + " registros de tipo " + tipo + " (sin contar los dados de alta).");
        }

        if (propietarioNuevo) {
            propietarioDao.insertar(mascota.getPropietario());
        }
        try {
            mascotaDao.insertar(mascota);
        } catch (PersistenciaException e) {
            if (propietarioNuevo) {
                propietarioDao.eliminar(rut);
            }
            throw e;
        }
    }

    public void actualizarMascota(Mascota mascota) throws ValidacionException, PersistenciaException {
        Mascota actual = obtenerExistente(mascota.getCodigoFicha());
        if (actual.getEstado().esUltimo()) {
            throw new ValidacionException("La ficha " + actual.getCodigoFicha() + " está en estado "
                    + actual.getEstado() + " y no puede editarse.");
        }
        if (!actual.getTipo().equals(mascota.getTipo())) {
            throw new ValidacionException("No se puede cambiar el tipo de una mascota ya registrada.");
        }
        EstadoAtencion nuevo = mascota.getEstado();
        if (nuevo != actual.getEstado() && nuevo != actual.getEstado().siguiente()) {
            throw new ValidacionException("El estado solo puede cambiar de " + actual.getEstado()
                    + " a " + actual.getEstado().siguiente() + ".");
        }
        mascotaDao.actualizar(mascota);
    }

    public void avanzarEstado(String codigoFicha) throws ValidacionException, PersistenciaException {
        Mascota actual = obtenerExistente(codigoFicha);
        if (actual.getEstado().esUltimo()) {
            throw new ValidacionException("La ficha " + codigoFicha + " ya está en el último estado ("
                    + actual.getEstado() + ").");
        }
        actual.setEstado(actual.getEstado().siguiente());
        mascotaDao.actualizar(actual);
    }

    public void eliminarMascota(String codigoFicha) throws ValidacionException, PersistenciaException {
        Mascota actual = obtenerExistente(codigoFicha);
        if (actual.getEstado().esUltimo()) {
            throw new ValidacionException("La ficha " + codigoFicha + " está en estado "
                    + actual.getEstado() + " y no puede eliminarse.");
        }
        if (!mascotaDao.eliminar(codigoFicha)) {
            throw new PersistenciaException("No se eliminó ningún registro.");
        }
    }

    private Mascota obtenerExistente(String codigoFicha) throws ValidacionException, PersistenciaException {
        return mascotaDao.buscarPorCodigo(codigoFicha)
                .orElseThrow(() -> new ValidacionException("La ficha " + codigoFicha + " no existe."));
    }
}
