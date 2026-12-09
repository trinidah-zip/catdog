package cl.duoc.catdog.dao;

import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.model.Propietario;

import java.util.List;
import java.util.Optional;

public interface PropietarioDao {
    void insertar(Propietario propietario) throws PersistenciaException;

    boolean eliminar(String rut) throws PersistenciaException;

    boolean existe(String rut) throws PersistenciaException;

    Optional<Propietario> buscarPorRut(String rut) throws PersistenciaException;

    List<Propietario> listarTodos() throws PersistenciaException;

}
