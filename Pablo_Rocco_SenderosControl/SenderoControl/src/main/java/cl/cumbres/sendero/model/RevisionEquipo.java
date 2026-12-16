package cl.cumbres.sendero.model;

import java.util.List;

public interface RevisionEquipo {
    List<String> getEquipoObligatorio();

    boolean isEquipoRevisado();

    void setEquipoRevisado(boolean equipoRevisado);
}
