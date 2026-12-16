package cl.cumbres.sendero.model;

public enum Turno {
    MANANA("Mañana", "08:00 - 14:00"),
    TARDE("Tarde", "14:00 - 16:00");

    private final String nombre;
    private final String horario;

    Turno(String nombre, String horario) {
        this.nombre = nombre;
        this.horario = horario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getHorario() {
        return horario;
    }

    @Override
    public String toString() {
        return nombre + " (" + horario + ")";
    }
}
