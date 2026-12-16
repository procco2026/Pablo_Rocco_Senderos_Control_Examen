package cl.cumbres.sendero.dao;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public String getDetalle() {
        return getCause() == null ? getMessage() : getMessage() + System.lineSeparator() + System.lineSeparator()
                + "Detalle: " + getCause().getMessage();
    }
}
