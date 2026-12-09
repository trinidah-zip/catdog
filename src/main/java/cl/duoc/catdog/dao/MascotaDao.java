package cl.duoc.catdog.dao;

import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.model.EstadoAtencion;
import cl.duoc.catdog.model.Mascota;

import java.util.List;
import java.util.Optional;

public interface MascotaDao {

    void insertar(Mascota mascota) throws PersistenciaException;

    void actualizar(Mascota mascota) throws PersistenciaException;

    boolean eliminar(String codigoFicha) throws PersistenciaException;

    Optional<Mascota> buscarPorCodigo(String codigoFicha) throws PersistenciaException;

    List<Mascota> listarTodas() throws PersistenciaException;

    boolean existeCodigo(String codigoFicha) throws PersistenciaException;

    int contarPorPropietario(String rut) throws PersistenciaException;

    int contarPorTipoExcluyendoEstado(String tipo, EstadoAtencion excluido) throws PersistenciaException;

}
