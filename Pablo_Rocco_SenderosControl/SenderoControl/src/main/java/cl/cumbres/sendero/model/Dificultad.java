package cl.cumbres.sendero.model;

public enum Dificultad {
    BAJA("Baja"),
    MEDIA("Media");

    private final String nombre;

    Dificultad(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
