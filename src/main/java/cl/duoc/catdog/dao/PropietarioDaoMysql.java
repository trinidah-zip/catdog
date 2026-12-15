package cl.duoc.catdog.dao;

import cl.duoc.catdog.conexion.ConexionBD;
import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class PropietarioDaoMysql implements PropietarioDao{

    private static final String INSERT =
            "INSERT INTO propietario (rut, nombre, apellido_paterno, apellido_materno, telefono) "
                    + "VALUES (?, ?, ?, ?, ?)";
    private static final String DELETE = "DELETE FROM propietario WHERE rut = ?";
    private static final String SELECT_BASE = "SELECT rut, nombre, apellido_paterno, apellido_materno, telefono FROM propietario";

    @Override
    public void insertar(Propietario p) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellidoPaterno());
            ps.setString(4, p.getApellidoMaterno());
            ps.setString(5, p.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se registró el propietario.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setString(1, rut);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existe(String rut) throws PersistenciaException {
        return buscarPorRut(rut).isPresent();
    }

    @Override
    public Optional<Propietario> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo consultar el propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Propietario> listarTodos() throws PersistenciaException {
        List<Propietario> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY apellido_paterno, apellido_materno, nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo listar los propietarios: " + e.getMessage(), e);
        }
        return lista;
    }

    private Propietario mapear(ResultSet rs) throws SQLException, ValidacionException {
        return new Propietario(rs.getString("rut"), rs.getString("nombre"),
                rs.getString("apellido_paterno"), rs.getString("apellido_materno"), rs.getString("telefono"));
    }
}
