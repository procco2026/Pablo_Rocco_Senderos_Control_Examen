package cl.cumbres.sendero.model;

import cl.cumbres.sendero.util.Validador;

import java.time.LocalDate;

public abstract class Permiso {
    public static final int PERSONAS_MINIMAS = 1;
    public static final int PERSONAS_MAXIMAS = 12;

    private final String codigo;
    private LocalDate fechaIngreso;
    private int cantidadPersonas;
    private String guardaparque;
    private Turno turno;
    private EstadoPermiso estado;
    private Visitante visitante;

    protected Permiso(String codigo) {
        this.codigo = Validador.codigo(codigo, getZona());
        this.estado = EstadoPermiso.inicial();
    }

    public static Permiso crear(Zona zona, String codigo) {
        Validador.seleccion(zona, "la zona");
        switch (zona) {
            case PRINCIPIANTE:
                return new PermisoPrincipiante(codigo);
            case INTERMEDIA:
                return new PermisoIntermedio(codigo);
            case PROFESIONAL:
                return new PermisoProfesional(codigo);
            default:
                throw new IllegalArgumentException("Zona no soportada: " + zona);
        }
    }

    public abstract Zona getZona();

    public abstract long calcularValor();

    public abstract String getDetalle();

    protected abstract void validarDatosPropios();

    public void validar() {
        Validador.seleccion(fechaIngreso, "la fecha de ingreso");
        Validador.rango(cantidadPersonas, PERSONAS_MINIMAS, PERSONAS_MAXIMAS, "cantidad de personas");
        Validador.requerido(guardaparque, "guardaparque");
        Validador.seleccion(turno, "el turno");
        Validador.seleccion(estado, "el estado");
        Validador.seleccion(visitante, "el visitante responsable");
        validarDatosPropios();
        validarRevisionEquipo();
    }

    private void validarRevisionEquipo() {
        if (estado != EstadoPermiso.REGISTRADO && this instanceof RevisionEquipo) {
            RevisionEquipo revision = (RevisionEquipo) this;
            if (!revision.isEquipoRevisado()) {
                throw new ValidacionException("Para el estado " + estado + " el guardaparque debe revisar el equipo obligatorio ("
                        + String.join(", ", revision.getEquipoObligatorio()) + ") y marcar \"Equipo obligatorio revisado\".");
            }
        }
    }

    public void avanzarEstado() {
        if (estado.esUltimo()) {
            throw new ReglaNegocioException("El permiso " + codigo + " ya se encuentra en estado " + estado + " y no puede avanzar.");
        }
        EstadoPermiso siguiente = estado.siguiente();
        if (siguiente == EstadoPermiso.EN_SENDERO && this instanceof RevisionEquipo) {
            RevisionEquipo revision = (RevisionEquipo) this;
            if (!revision.isEquipoRevisado()) {
                throw new ReglaNegocioException("Antes de ingresar al sendero el guardaparque debe revisar el equipo obligatorio: "
                        + String.join(", ", revision.getEquipoObligatorio()) + ".");
            }
        }
        estado = siguiente;
    }

    public void cambiarEstado(EstadoPermiso nuevoEstado) {
        Validador.seleccion(nuevoEstado, "el estado");
        if (nuevoEstado == estado) {
            return;
        }
        if (nuevoEstado != estado.siguiente()) {
            throw new ReglaNegocioException("El estado solo puede avanzar de " + estado + " a " + estado.siguiente() + ".");
        }
        avanzarEstado();
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = Validador.seleccion(fechaIngreso, "la fecha de ingreso");
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = Validador.rango(cantidadPersonas, PERSONAS_MINIMAS, PERSONAS_MAXIMAS, "cantidad de personas");
    }

    public String getGuardaparque() {
        return guardaparque;
    }

    public void setGuardaparque(String guardaparque) {
        this.guardaparque = Validador.texto(guardaparque, "guardaparque", 3, 80);
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = Validador.seleccion(turno, "el turno");
    }

    public EstadoPermiso getEstado() {
        return estado;
    }

    public void setEstado(EstadoPermiso estado) {
        this.estado = Validador.seleccion(estado, "el estado");
    }

    public Visitante getVisitante() {
        return visitante;
    }

    public void setVisitante(Visitante visitante) {
        this.visitante = Validador.seleccion(visitante, "el visitante responsable");
    }

    @Override
    public String toString() {
        return codigo + " - " + getZona() + " - " + estado;
    }
}
