package cl.duoc.catdog.dao;

import cl.duoc.catdog.conexion.ConexionBD;
import cl.duoc.catdog.dao.PersistenciaException;
import cl.duoc.catdog.dao.ValidacionException;
import cl.duoc.catdog.model.EstadoAtencion;
import cl.duoc.catdog.model.Gato;
import cl.duoc.catdog.model.Mascota;
import cl.duoc.catdog.model.NivelEnergia;
import cl.duoc.catdog.model.NivelIndependencia;
import cl.duoc.catdog.model.Perro;
import cl.duoc.catdog.model.Propietario;
import cl.duoc.catdog.model.TipoPelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class MascotaDaoMysql implements MascotaDao {

    private static final String SELECT_BASE =
            "SELECT m.codigo_ficha, m.nombre, m.edad, m.peso, m.tipo, m.estado, "
                    + "p.rut, p.nombre, p.apellido_paterno, p.apellido_materno, p.telefono, "
                    + "pe.nivel_energia, pe.raza, g.nivel_independencia, g.tipo_pelo "
                    + "FROM mascota m "
                    + "JOIN propietario p ON p.rut = m.rut_propietario "
                    + "LEFT JOIN perro pe ON pe.codigo_ficha = m.codigo_ficha "
                    + "LEFT JOIN gato g ON g.codigo_ficha = m.codigo_ficha";

    private static final String INSERT_MASCOTA =
            "INSERT INTO mascota (codigo_ficha, nombre, edad, peso, tipo, estado, rut_propietario) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String INSERT_PERRO =
            "INSERT INTO perro (codigo_ficha, nivel_energia, raza) VALUES (?, ?, ?)";
    private static final String INSERT_GATO =
            "INSERT INTO gato (codigo_ficha, nivel_independencia, tipo_pelo) VALUES (?, ?, ?)";

    private static final String UPDATE_MASCOTA =
            "UPDATE mascota SET nombre = ?, edad = ?, peso = ?, estado = ? WHERE codigo_ficha = ?";
    private static final String UPDATE_PERRO =
            "UPDATE perro SET nivel_energia = ?, raza = ? WHERE codigo_ficha = ?";
    private static final String UPDATE_GATO =
            "UPDATE gato SET nivel_independencia = ?, tipo_pelo = ? WHERE codigo_ficha = ?";

    private static final String DELETE_PERRO = "DELETE FROM perro WHERE codigo_ficha = ?";
    private static final String DELETE_GATO = "DELETE FROM gato WHERE codigo_ficha = ?";
    private static final String DELETE_MASCOTA = "DELETE FROM mascota WHERE codigo_ficha = ?";
    private static final String COUNT_CODIGO = "SELECT COUNT(*) FROM mascota WHERE codigo_ficha = ?";
    private static final String COUNT_PROPIETARIO = "SELECT COUNT(*) FROM mascota WHERE rut_propietario = ?";
    private static final String COUNT_TIPO = "SELECT COUNT(*) FROM mascota WHERE tipo = ? AND estado <> ?";

    @Override
    public void insertar(Mascota m) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(INSERT_MASCOTA)) {
                ps.setString(1, m.getCodigoFicha());
                ps.setString(2, m.getNombre());
                ps.setInt(3, m.getEdad());
                ps.setDouble(4, m.getPeso());
                ps.setString(5, m.getTipo());
                ps.setString(6, m.getEstado().name());
                ps.setString(7, m.getPropietario().getRut());
                exigirUnaFila(ps.executeUpdate(), "No se registró la mascota.");
            }
            if (m instanceof Perro p) {
                try (PreparedStatement ps = con.prepareStatement(INSERT_PERRO)) {
                    ps.setString(1, p.getCodigoFicha());
                    ps.setString(2, p.getNivelEnergia().name());
                    ps.setString(3, p.getRaza());
                    exigirUnaFila(ps.executeUpdate(), "No se registraron los datos del perro.");
                }
            } else if (m instanceof Gato g) {
                try (PreparedStatement ps = con.prepareStatement(INSERT_GATO)) {
                    ps.setString(1, g.getCodigoFicha());
                    ps.setString(2, g.getNivelIndependencia().name());
                    ps.setString(3, g.getTipoPelo().name());
                    exigirUnaFila(ps.executeUpdate(), "No se registraron los datos del gato.");
                }
            }
            con.commit();
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaException("No se pudo registrar la mascota: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public void actualizar(Mascota m) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(UPDATE_MASCOTA)) {
                ps.setString(1, m.getNombre());
                ps.setInt(2, m.getEdad());
                ps.setDouble(3, m.getPeso());
                ps.setString(4, m.getEstado().name());
                ps.setString(5, m.getCodigoFicha());
                exigirUnaFila(ps.executeUpdate(), "No se encontró la mascota a actualizar.");
            }
            if (m instanceof Perro p) {
                try (PreparedStatement ps = con.prepareStatement(UPDATE_PERRO)) {
                    ps.setString(1, p.getNivelEnergia().name());
                    ps.setString(2, p.getRaza());
                    ps.setString(3, p.getCodigoFicha());
                    exigirUnaFila(ps.executeUpdate(), "No se actualizaron los datos del perro.");
                }
            } else if (m instanceof Gato g) {
                try (PreparedStatement ps = con.prepareStatement(UPDATE_GATO)) {
                    ps.setString(1, g.getNivelIndependencia().name());
                    ps.setString(2, g.getTipoPelo().name());
                    ps.setString(3, g.getCodigoFicha());
                    exigirUnaFila(ps.executeUpdate(), "No se actualizaron los datos del gato.");
                }
            }
            con.commit();
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaException("No se pudo actualizar la mascota: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public boolean eliminar(String codigoFicha) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);
            borrar(con, DELETE_PERRO, codigoFicha);
            borrar(con, DELETE_GATO, codigoFicha);
            int filas = borrar(con, DELETE_MASCOTA, codigoFicha);
            con.commit();
            return filas > 0;
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaException("No se pudo eliminar la mascota: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private int borrar(Connection con, String sql, String codigoFicha) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoFicha);
            return ps.executeUpdate();
        }
    }

    @Override
    public Optional<Mascota> buscarPorCodigo(String codigoFicha) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE m.codigo_ficha = ?")) {
            ps.setString(1, codigoFicha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs, new HashMap<>())) : Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo consultar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mascota> listarTodas() throws PersistenciaException {
        List<Mascota> lista = new ArrayList<>();
        Map<String, Propietario> propietarios = new HashMap<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY m.codigo_ficha");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs, propietarios));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudo listar las mascotas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigoFicha) throws PersistenciaException {
        return contar(COUNT_CODIGO, codigoFicha) > 0;
    }

    @Override
    public int contarPorPropietario(String rut) throws PersistenciaException {
        return contar(COUNT_PROPIETARIO, rut);
    }

    @Override
    public int contarPorTipoExcluyendoEstado(String tipo, EstadoAtencion excluido) throws PersistenciaException {
        return contar(COUNT_TIPO, tipo, excluido.name());
    }

    // ---- utilidades privadas ----

    private int contar(String sql, String... parametros) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la base de datos: " + e.getMessage(), e);
        }
    }

    /**
     * Convierte una fila en un objeto del modelo. Los propietarios se reutilizan (un solo objeto por RUT)
     * para que cada uno conozca todas sus mascotas.
     */
    private Mascota mapear(ResultSet rs, Map<String, Propietario> propietarios)
            throws SQLException, ValidacionException {
        String rut = rs.getString("rut");
        Propietario propietario = propietarios.get(rut);
        if (propietario == null) {
            propietario = new Propietario(rut, rs.getString("nombre"), rs.getString("apellido_paterno"),
                    rs.getString("apellido_materno"), rs.getString("telefono"));
            propietarios.put(rut, propietario);
        }
        String codigo = rs.getString("codigo_ficha");
        String nombre = rs.getString("nombre");
        int edad = rs.getInt("edad");
        double peso = rs.getDouble("peso");
        EstadoAtencion estado = EstadoAtencion.valueOf(rs.getString("estado"));

        Mascota mascota;
        if ("Perro".equals(rs.getString("tipo"))) {
            mascota = new Perro(codigo, nombre, edad, peso, estado, propietario,
                    NivelEnergia.valueOf(rs.getString("nivel_energia")), rs.getString("raza"));
        } else {
            mascota = new Gato(codigo, nombre, edad, peso, estado, propietario,
                    NivelIndependencia.valueOf(rs.getString("nivel_independencia")),
                    TipoPelo.valueOf(rs.getString("tipo_pelo")));
        }
        propietario.agregarMascota(mascota);
        return mascota;
    }

    private void exigirUnaFila(int filasAfectadas, String mensaje) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException(mensaje);
        }
    }

    private void revertir(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo revertir la transacción: " + e.getMessage());
            }
        }
    }
}
