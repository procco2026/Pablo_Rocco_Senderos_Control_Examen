package cl.cumbres.sendero.repository;

import cl.cumbres.sendero.dao.PermisoBaseDatosDAO;
import cl.cumbres.sendero.dao.PermisoDAO;
import cl.cumbres.sendero.dao.VisitanteBaseDatosDAO;
import cl.cumbres.sendero.dao.VisitanteDAO;
import cl.cumbres.sendero.model.EstadoPermiso;
import cl.cumbres.sendero.model.Permiso;
import cl.cumbres.sendero.model.ReglaNegocioException;
import cl.cumbres.sendero.model.RevisionEquipo;
import cl.cumbres.sendero.model.Visitante;
import cl.cumbres.sendero.model.Zona;

import java.util.List;

public class PermisoRepository {
    private final PermisoDAO permisoDAO;
    private final VisitanteDAO visitanteDAO;

    public PermisoRepository() {
        this.permisoDAO = new PermisoBaseDatosDAO();
        this.visitanteDAO = new VisitanteBaseDatosDAO();
    }

    public List<Permiso> listar() {
        return permisoDAO.obtenerTodos();
    }

    public String sugerirCodigo(Zona zona) {
        return permisoDAO.siguienteCodigo(zona);
    }

    public void registrar(Permiso permiso, Visitante nuevoVisitante) {
        permiso.validar();
        if (permiso.getEstado() != EstadoPermiso.inicial()) {
            throw new ReglaNegocioException("Todo permiso nuevo se registra en estado " + EstadoPermiso.inicial() + ".");
        }
        if (permisoDAO.existeCodigo(permiso.getCodigo())) {
            throw new ReglaNegocioException("Ya existe un permiso con el código " + permiso.getCodigo()
                    + ". Los códigos no se pueden repetir.");
        }
        verificarVisitante(permiso, nuevoVisitante);
        if (nuevoVisitante != null) {
            visitanteDAO.insertar(nuevoVisitante);
        }
        permisoDAO.insertar(permiso);
    }

    public void actualizar(Permiso permiso, Visitante nuevoVisitante) {
        permiso.validar();
        Permiso actual = buscarExistente(permiso.getCodigo());
        verificarNoFinalizado(actual, "editarse");
        if (actual.getZona() != permiso.getZona()) {
            throw new ReglaNegocioException("La zona de un permiso no se puede modificar porque forma parte de su código.");
        }
        verificarVisitante(permiso, nuevoVisitante);
        if (nuevoVisitante != null) {
            visitanteDAO.insertar(nuevoVisitante);
        }
        permisoDAO.actualizar(permiso);
    }

    public EstadoPermiso avanzarEstado(String codigo, boolean equipoConfirmado) {
        Permiso permiso = buscarExistente(codigo);
        if (equipoConfirmado && permiso instanceof RevisionEquipo) {
            ((RevisionEquipo) permiso).setEquipoRevisado(true);
        }
        permiso.avanzarEstado();
        permisoDAO.actualizar(permiso);
        return permiso.getEstado();
    }

    public void eliminar(String codigo) {
        Permiso permiso = buscarExistente(codigo);
        verificarNoFinalizado(permiso, "eliminarse");
        if (permiso.getEstado() == EstadoPermiso.EN_SENDERO) {
            throw new ReglaNegocioException("El permiso " + codigo + " está en sendero: el grupo sigue en la montaña "
                    + "y no puede eliminarse. Márquelo como retornado cuando regrese.");
        }
        permisoDAO.eliminar(permiso);
    }

    public long valorEliminados() {
        return permisoDAO.obtenerValorEliminados();
    }

    private void verificarNoFinalizado(Permiso permiso, String accion) {
        if (permiso.getEstado().esUltimo()) {
            throw new ReglaNegocioException("El permiso " + permiso.getCodigo() + " está "
                    + permiso.getEstado().getNombre().toLowerCase() + " (último estado) y ya no puede " + accion + ".");
        }
    }

    private Permiso buscarExistente(String codigo) {
        Permiso permiso = permisoDAO.buscarPorCodigo(codigo);
        if (permiso == null) {
            throw new ReglaNegocioException("El permiso " + codigo + " ya no existe en la base de datos.");
        }
        return permiso;
    }

    private void verificarVisitante(Permiso permiso, Visitante nuevoVisitante) {
        if (nuevoVisitante != null) {
            if (visitanteDAO.existeRut(nuevoVisitante.getRut())) {
                throw new ReglaNegocioException("El RUT " + nuevoVisitante.getRut()
                        + " ya está registrado. Selecciónelo en la lista de visitantes registrados.");
            }
            return;
        }
        Visitante visitante = permiso.getVisitante();
        if (!visitanteDAO.existeRut(visitante.getRut())) {
            throw new ReglaNegocioException("El visitante " + visitante.getRut() + " ya no existe en la base de datos.");
        }
    }
}
