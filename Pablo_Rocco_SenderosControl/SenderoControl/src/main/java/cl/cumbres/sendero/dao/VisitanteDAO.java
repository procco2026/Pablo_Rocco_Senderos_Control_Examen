package cl.cumbres.sendero.dao;

import cl.cumbres.sendero.model.Visitante;

import java.util.List;

public interface VisitanteDAO {
    List<Visitante> obtenerTodos();

    Visitante buscarPorRut(String rut);

    void insertar(Visitante visitante);

    boolean existeRut(String rut);
}
