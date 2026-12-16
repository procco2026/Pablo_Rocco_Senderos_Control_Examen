package cl.cumbres.sendero.dao;

import cl.cumbres.sendero.model.Permiso;
import cl.cumbres.sendero.model.Zona;

import java.util.List;

public interface PermisoDAO {
    List<Permiso> obtenerTodos();

    Permiso buscarPorCodigo(String codigo);

    void insertar(Permiso permiso);

    void actualizar(Permiso permiso);

    void eliminar(Permiso permiso);

    long obtenerValorEliminados();

    boolean existeCodigo(String codigo);

    String siguienteCodigo(Zona zona);
}
