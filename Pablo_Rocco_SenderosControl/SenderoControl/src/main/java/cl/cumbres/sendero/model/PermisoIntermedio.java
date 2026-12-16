package cl.cumbres.sendero.model;

import cl.cumbres.sendero.util.Validador;

import java.util.List;

public class PermisoIntermedio extends Permiso implements RevisionEquipo {
    public static final long VALOR_POR_PERSONA = 6_000;
    public static final long VALOR_NOCHE_POR_PERSONA = 3_500;
    public static final int NOCHES_MINIMAS = 1;
    public static final int NOCHES_MAXIMAS = 3;
    public static final List<String> EQUIPO_OBLIGATORIO = List.of(
            "Carpa", "Saco de dormir", "Linterna frontal", "Botiquín", "Ropa térmica");

    private int noches;
    private Camping camping;
    private boolean equipoRevisado;

    public PermisoIntermedio(String codigo) {
        super(codigo);
    }

    @Override
    public Zona getZona() {
        return Zona.INTERMEDIA;
    }

    @Override
    public long calcularValor() {
        return VALOR_POR_PERSONA * getCantidadPersonas() + VALOR_NOCHE_POR_PERSONA * getCantidadPersonas() * noches;
    }

    @Override
    public String getDetalle() {
        return noches + (noches == 1 ? " noche" : " noches") + " · " + camping
                + " · " + (equipoRevisado ? "Equipo revisado" : "Equipo pendiente");
    }

    @Override
    protected void validarDatosPropios() {
        Validador.rango(noches, NOCHES_MINIMAS, NOCHES_MAXIMAS, "noches");
        Validador.seleccion(camping, "el camping");
    }

    @Override
    public List<String> getEquipoObligatorio() {
        return EQUIPO_OBLIGATORIO;
    }

    @Override
    public boolean isEquipoRevisado() {
        return equipoRevisado;
    }

    @Override
    public void setEquipoRevisado(boolean equipoRevisado) {
        this.equipoRevisado = equipoRevisado;
    }

    public int getNoches() {
        return noches;
    }

    public void setNoches(int noches) {
        this.noches = Validador.rango(noches, NOCHES_MINIMAS, NOCHES_MAXIMAS, "noches");
    }

    public Camping getCamping() {
        return camping;
    }

    public void setCamping(Camping camping) {
        this.camping = Validador.seleccion(camping, "el camping");
    }
}
