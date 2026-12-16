package cl.cumbres.sendero.dao;

import cl.cumbres.sendero.model.Camping;
import cl.cumbres.sendero.model.Dificultad;
import cl.cumbres.sendero.model.EstadoPermiso;
import cl.cumbres.sendero.model.Permiso;
import cl.cumbres.sendero.model.PermisoIntermedio;
import cl.cumbres.sendero.model.PermisoPrincipiante;
import cl.cumbres.sendero.model.PermisoProfesional;
import cl.cumbres.sendero.model.Turno;
import cl.cumbres.sendero.model.Visitante;
import cl.cumbres.sendero.model.Zona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PermisoBaseDatosDAO implements PermisoDAO {
    private static final String SQL_SELECT_BASE =
            "SELECT p.codigo, p.zona, p.fecha_ingreso, p.cantidad_personas, p.guardaparque, p.turno, p.estado, "
                    + "v.rut, v.nombre_completo, v.telefono, "
                    + "pp.duracion_horas, pp.dificultad, "
                    + "pin.noches, pin.camping, pin.equipo_revisado AS equipo_intermedio, "
                    + "ppr.dias_expedicion, ppr.guia_certificado, ppr.equipo_revisado AS equipo_profesional "
                    + "FROM permiso p "
                    + "INNER JOIN visitante v ON v.rut = p.rut_visitante "
                    + "LEFT JOIN permiso_principiante pp ON pp.codigo = p.codigo "
                    + "LEFT JOIN permiso_intermedio pin ON pin.codigo = p.codigo "
                    + "LEFT JOIN permiso_profesional ppr ON ppr.codigo = p.codigo ";

    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY p.fecha_ingreso, p.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT_BASE + "WHERE p.codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO permiso (codigo, zona, fecha_ingreso, cantidad_personas, guardaparque, turno, estado, rut_visitante) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE permiso SET fecha_ingreso = ?, cantidad_personas = ?, guardaparque = ?, turno = ?, estado = ?, "
                    + "rut_visitante = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM permiso WHERE codigo = ?";
    private static final String SQL_SUMAR_ELIMINADO =
            "INSERT INTO recaudacion (id, valor_eliminados) VALUES (1, ?) "
                    + "ON DUPLICATE KEY UPDATE valor_eliminados = valor_eliminados + ?";
    private static final String SQL_VALOR_ELIMINADOS = "SELECT COALESCE(SUM(valor_eliminados), 0) FROM recaudacion";

    private static final String SQL_INSERTAR_PRINCIPIANTE =
            "INSERT INTO permiso_principiante (duracion_horas, dificultad, codigo) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR_PRINCIPIANTE =
            "UPDATE permiso_principiante SET duracion_horas = ?, dificultad = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_INTERMEDIO =
            "INSERT INTO permiso_intermedio (noches, camping, equipo_revisado, codigo) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_INTERMEDIO =
            "UPDATE permiso_intermedio SET noches = ?, camping = ?, equipo_revisado = ? WHERE codigo = ?";
    private static final String SQL_INSERTAR_PROFESIONAL =
            "INSERT INTO permiso_profesional (dias_expedicion, guia_certificado, equipo_revisado, codigo) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_PROFESIONAL =
            "UPDATE permiso_profesional SET dias_expedicion = ?, guia_certificado = ?, equipo_revisado = ? WHERE codigo = ?";

    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM permiso WHERE codigo = ?";
    private static final String SQL_MAXIMO_NUMERO =
            "SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(codigo, '-', -1) AS UNSIGNED)), 0) FROM permiso WHERE zona = ?";

    @Override
    public void insertar(Permiso permiso) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
                ps.setString(1, permiso.getCodigo());
                ps.setString(2, permiso.getZona().name());
                ps.setObject(3, permiso.getFechaIngreso());
                ps.setInt(4, permiso.getCantidadPersonas());
                ps.setString(5, permiso.getGuardaparque());
                ps.setString(6, permiso.getTurno().name());
                ps.setString(7, permiso.getEstado().name());
                ps.setString(8, permiso.getVisitante().getRut());
                ps.executeUpdate();
                guardarDatosPropios(conexion, permiso, true);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el permiso " + permiso.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Permiso permiso) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                ps.setObject(1, permiso.getFechaIngreso());
                ps.setInt(2, permiso.getCantidadPersonas());
                ps.setString(3, permiso.getGuardaparque());
                ps.setString(4, permiso.getTurno().name());
                ps.setString(5, permiso.getEstado().name());
                ps.setString(6, permiso.getVisitante().getRut());
                ps.setString(7, permiso.getCodigo());
                if (ps.executeUpdate() == 0) {
                    conexion.rollback();
                    throw new PersistenciaException("No existe un permiso con código " + permiso.getCodigo() + ".");
                }
                guardarDatosPropios(conexion, permiso, false);
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el permiso " + permiso.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(Permiso permiso) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR);
                 PreparedStatement suma = conexion.prepareStatement(SQL_SUMAR_ELIMINADO)) {
                ps.setString(1, permiso.getCodigo());
                if (ps.executeUpdate() > 0) {
                    long valor = permiso.calcularValor();
                    suma.setLong(1, valor);
                    suma.setLong(2, valor);
                    suma.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el permiso " + permiso.getCodigo() + ".", e);
        }
    }

    @Override
    public long obtenerValorEliminados() {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_VALOR_ELIMINADOS);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener el valor acumulado.", e);
        }
    }

    @Override
    public Permiso buscarPorCodigo(String codigo) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el permiso " + codigo + ".", e);
        }
    }

    @Override
    public List<Permiso> obtenerTodos() {
        List<Permiso> permisos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                permisos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener la lista de permisos.", e);
        }
        return permisos;
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return contar(SQL_EXISTE, codigo) > 0;
    }

    @Override
    public String siguienteCodigo(Zona zona) {
        int siguiente = contar(SQL_MAXIMO_NUMERO, zona.name()) + 1;
        return siguiente > 9999 ? zona.getPrefijo() + "-" : String.format("%s-%04d", zona.getPrefijo(), siguiente);
    }

    private int contar(String sql, String... parametros) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo realizar la consulta de permisos.", e);
        }
    }

    private void guardarDatosPropios(Connection conexion, Permiso permiso, boolean nuevo) throws SQLException {
        if (permiso instanceof PermisoPrincipiante) {
            PermisoPrincipiante principiante = (PermisoPrincipiante) permiso;
            try (PreparedStatement ps = conexion.prepareStatement(nuevo ? SQL_INSERTAR_PRINCIPIANTE : SQL_ACTUALIZAR_PRINCIPIANTE)) {
                ps.setInt(1, principiante.getDuracionHoras());
                ps.setString(2, principiante.getDificultad().name());
                ps.setString(3, principiante.getCodigo());
                ps.executeUpdate();
            }
        } else if (permiso instanceof PermisoIntermedio) {
            PermisoIntermedio intermedio = (PermisoIntermedio) permiso;
            try (PreparedStatement ps = conexion.prepareStatement(nuevo ? SQL_INSERTAR_INTERMEDIO : SQL_ACTUALIZAR_INTERMEDIO)) {
                ps.setInt(1, intermedio.getNoches());
                ps.setString(2, intermedio.getCamping().name());
                ps.setBoolean(3, intermedio.isEquipoRevisado());
                ps.setString(4, intermedio.getCodigo());
                ps.executeUpdate();
            }
        } else if (permiso instanceof PermisoProfesional) {
            PermisoProfesional profesional = (PermisoProfesional) permiso;
            try (PreparedStatement ps = conexion.prepareStatement(nuevo ? SQL_INSERTAR_PROFESIONAL : SQL_ACTUALIZAR_PROFESIONAL)) {
                ps.setInt(1, profesional.getDiasExpedicion());
                ps.setBoolean(2, profesional.isGuiaCertificado());
                ps.setBoolean(3, profesional.isEquipoRevisado());
                ps.setString(4, profesional.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    private Permiso mapear(ResultSet rs) throws SQLException {
        Permiso permiso = Permiso.crear(Zona.valueOf(rs.getString("zona")), rs.getString("codigo"));
        permiso.setFechaIngreso(rs.getObject("fecha_ingreso", LocalDate.class));
        permiso.setCantidadPersonas(rs.getInt("cantidad_personas"));
        permiso.setGuardaparque(rs.getString("guardaparque"));
        permiso.setTurno(Turno.valueOf(rs.getString("turno")));
        permiso.setEstado(EstadoPermiso.valueOf(rs.getString("estado")));
        Visitante visitante = new Visitante(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("telefono"));
        permiso.setVisitante(visitante);
        if (permiso instanceof PermisoPrincipiante) {
            PermisoPrincipiante principiante = (PermisoPrincipiante) permiso;
            principiante.setDuracionHoras(rs.getInt("duracion_horas"));
            principiante.setDificultad(Dificultad.valueOf(rs.getString("dificultad")));
        } else if (permiso instanceof PermisoIntermedio) {
            PermisoIntermedio intermedio = (PermisoIntermedio) permiso;
            intermedio.setNoches(rs.getInt("noches"));
            intermedio.setCamping(Camping.valueOf(rs.getString("camping")));
            intermedio.setEquipoRevisado(rs.getBoolean("equipo_intermedio"));
        } else if (permiso instanceof PermisoProfesional) {
            PermisoProfesional profesional = (PermisoProfesional) permiso;
            profesional.setDiasExpedicion(rs.getInt("dias_expedicion"));
            profesional.setGuiaCertificado(rs.getBoolean("guia_certificado"));
            profesional.setEquipoRevisado(rs.getBoolean("equipo_profesional"));
        }
        return permiso;
    }
}
