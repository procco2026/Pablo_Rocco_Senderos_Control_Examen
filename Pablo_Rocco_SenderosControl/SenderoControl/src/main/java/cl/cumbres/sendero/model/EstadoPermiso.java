package cl.cumbres.sendero.model;

public enum EstadoPermiso {
    REGISTRADO("Registrado"),
    EN_SENDERO("En sendero"),
    RETORNADO("Retornado");

    private final String nombre;

    EstadoPermiso(String nombre) {
        this.nombre = nombre;
    }

    public static EstadoPermiso inicial() {
        return values()[0];
    }

    public EstadoPermiso siguiente() {
        EstadoPermiso[] estados = values();
        return ordinal() + 1 < estados.length ? estados[ordinal() + 1] : null;
    }

    public boolean esUltimo() {
        return siguiente() == null;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
