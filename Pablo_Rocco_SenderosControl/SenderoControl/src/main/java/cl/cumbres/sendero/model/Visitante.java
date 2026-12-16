package cl.cumbres.sendero.model;

import cl.cumbres.sendero.util.Validador;

import java.util.Objects;

public class Visitante {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Visitante(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validador.rut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validador.texto(nombreCompleto, "nombre completo", 3, 100);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitante)) {
            return false;
        }
        return Objects.equals(rut, ((Visitante) o).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
