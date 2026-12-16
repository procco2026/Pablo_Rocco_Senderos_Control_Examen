package cl.cumbres.sendero.repository;

import cl.cumbres.sendero.dao.VisitanteBaseDatosDAO;
import cl.cumbres.sendero.dao.VisitanteDAO;
import cl.cumbres.sendero.model.Visitante;

import java.util.List;

public class VisitanteRepository {
    private final VisitanteDAO visitanteDAO;

    public VisitanteRepository() {
        this.visitanteDAO = new VisitanteBaseDatosDAO();
    }

    public List<Visitante> listar() {
        return visitanteDAO.obtenerTodos();
    }
}
