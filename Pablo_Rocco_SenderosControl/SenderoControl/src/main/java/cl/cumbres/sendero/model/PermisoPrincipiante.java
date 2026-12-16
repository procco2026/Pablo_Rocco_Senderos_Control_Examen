package cl.cumbres.sendero.model;

import cl.cumbres.sendero.util.Validador;

public class PermisoPrincipiante extends Permiso {
    public static final long VALOR_POR_PERSONA = 4_000;
    public static final int HORAS_MINIMAS = 1;
    public static final int HORAS_MAXIMAS = 10;

    private int duracionHoras;
    private Dificultad dificultad;

    public PermisoPrincipiante(String codigo) {
        super(codigo);
    }

    @Override
    public Zona getZona() {
        return Zona.PRINCIPIANTE;
    }

    @Override
    public long calcularValor() {
        return VALOR_POR_PERSONA * getCantidadPersonas();
    }

    @Override
    public String getDetalle() {
        return duracionHoras + " h · Dificultad " + (dificultad == null ? "-" : dificultad.toString().toLowerCase());
    }

    @Override
    protected void validarDatosPropios() {
        Validador.rango(duracionHoras, HORAS_MINIMAS, HORAS_MAXIMAS, "duración (horas)");
        Validador.seleccion(dificultad, "la dificultad");
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        this.duracionHoras = Validador.rango(duracionHoras, HORAS_MINIMAS, HORAS_MAXIMAS, "duración (horas)");
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public void setDificultad(Dificultad dificultad) {
        this.dificultad = Validador.seleccion(dificultad, "la dificultad");
    }
}
