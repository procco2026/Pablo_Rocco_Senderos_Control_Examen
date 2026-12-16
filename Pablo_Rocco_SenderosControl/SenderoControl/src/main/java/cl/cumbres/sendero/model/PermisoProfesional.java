package cl.cumbres.sendero.model;

import cl.cumbres.sendero.util.Validador;

import java.util.List;

public class PermisoProfesional extends Permiso implements RevisionEquipo {
    public static final long VALOR_POR_PERSONA = 18_000;
    public static final long RECARGO_SIN_GUIA = 25_000;
    public static final int DIAS_MINIMOS = 1;
    public static final int DIAS_MAXIMOS = 5;
    public static final List<String> EQUIPO_OBLIGATORIO = List.of(
            "Casco", "Arnés", "Crampones", "Piolet", "Radio VHF", "Botiquín de montaña");

    private int diasExpedicion;
    private boolean guiaCertificado;
    private boolean equipoRevisado;

    public PermisoProfesional(String codigo) {
        super(codigo);
    }

    @Override
    public Zona getZona() {
        return Zona.PROFESIONAL;
    }

    @Override
    public long calcularValor() {
        return VALOR_POR_PERSONA * getCantidadPersonas() + (guiaCertificado ? 0 : RECARGO_SIN_GUIA);
    }

    @Override
    public String getDetalle() {
        return diasExpedicion + (diasExpedicion == 1 ? " día" : " días") + " · "
                + (guiaCertificado ? "Con guía certificado" : "Sin guía certificado")
                + " · " + (equipoRevisado ? "Equipo revisado" : "Equipo pendiente");
    }

    @Override
    protected void validarDatosPropios() {
        Validador.rango(diasExpedicion, DIAS_MINIMOS, DIAS_MAXIMOS, "días de expedición");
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

    public int getDiasExpedicion() {
        return diasExpedicion;
    }

    public void setDiasExpedicion(int diasExpedicion) {
        this.diasExpedicion = Validador.rango(diasExpedicion, DIAS_MINIMOS, DIAS_MAXIMOS, "días de expedición");
    }

    public boolean isGuiaCertificado() {
        return guiaCertificado;
    }

    public void setGuiaCertificado(boolean guiaCertificado) {
        this.guiaCertificado = guiaCertificado;
    }
}
