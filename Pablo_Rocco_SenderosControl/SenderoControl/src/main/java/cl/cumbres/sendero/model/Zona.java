package cl.cumbres.sendero.model;

public enum Zona {
    PRINCIPIANTE("Principiante", "ED"),
    INTERMEDIA("Intermedia", "C"),
    PROFESIONAL("Profesional", "AP");

    private final String nombre;
    private final String prefijo;

    Zona(String nombre, String prefijo) {
        this.nombre = nombre;
        this.prefijo = prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrefijo() {
        return prefijo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
