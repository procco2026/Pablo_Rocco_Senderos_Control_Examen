package cl.cumbres.sendero.dao;

import cl.cumbres.sendero.model.Visitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VisitanteBaseDatosDAO implements VisitanteDAO {
    private static final String SQL_INSERTAR =
            "INSERT INTO visitante (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono FROM visitante WHERE rut = ?";
    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono FROM visitante ORDER BY nombre_completo";
    private static final String SQL_EXISTE =
            "SELECT COUNT(*) FROM visitante WHERE rut = ?";

    @Override
    public void insertar(Visitante visitante) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, visitante.getRut());
            ps.setString(2, visitante.getNombreCompleto());
            ps.setString(3, visitante.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el visitante " + visitante.getRut() + ".", e);
        }
    }

    @Override
    public Visitante buscarPorRut(String rut) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el visitante " + rut + ".", e);
        }
    }

    @Override
    public List<Visitante> obtenerTodos() {
        List<Visitante> visitantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                visitantes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de visitantes.", e);
        }
        return visitantes;
    }

    @Override
    public boolean existeRut(String rut) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el RUT " + rut + ".", e);
        }
    }

    private Visitante mapear(ResultSet rs) throws SQLException {
        return new Visitante(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
    }
}
