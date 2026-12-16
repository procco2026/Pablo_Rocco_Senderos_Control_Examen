package cl.cumbres.sendero.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PermisoTest {
    @Test
    void calculaValorZonaPrincipiante() {
        PermisoPrincipiante permiso = new PermisoPrincipiante("ED-0015");
        permiso.setCantidadPersonas(4);
        assertEquals(16_000, permiso.calcularValor());
    }

    @Test
    void calculaValorZonaIntermedia() {
        PermisoIntermedio permiso = new PermisoIntermedio("C-0001");
        permiso.setCantidadPersonas(3);
        permiso.setNoches(2);
        assertEquals(3 * 6_000 + 3 * 3_500 * 2, permiso.calcularValor());
    }

    @Test
    void calculaValorZonaProfesionalConYSinGuia() {
        PermisoProfesional permiso = new PermisoProfesional("AP-0203");
        permiso.setCantidadPersonas(2);
        permiso.setGuiaCertificado(true);
        assertEquals(36_000, permiso.calcularValor());
        permiso.setGuiaCertificado(false);
        assertEquals(61_000, permiso.calcularValor());
    }

    @Test
    void creaElTipoSegunLaZona() {
        assertTrue(Permiso.crear(Zona.PRINCIPIANTE, "ED-0001") instanceof PermisoPrincipiante);
        assertTrue(Permiso.crear(Zona.INTERMEDIA, "C-0001") instanceof RevisionEquipo);
        assertTrue(Permiso.crear(Zona.PROFESIONAL, "AP-0001") instanceof RevisionEquipo);
    }

    @Test
    void rechazaCodigoConPrefijoDeOtraZona() {
        assertThrows(ValidacionException.class, () -> new PermisoIntermedio("ED-0001"));
        assertThrows(ValidacionException.class, () -> new PermisoPrincipiante("ED-15"));
    }

    @Test
    void rechazaDatosFueraDeRango() {
        PermisoPrincipiante permiso = new PermisoPrincipiante("ED-0002");
        assertThrows(ValidacionException.class, () -> permiso.setCantidadPersonas(13));
        assertThrows(ValidacionException.class, () -> permiso.setDuracionHoras(11));
        PermisoIntermedio intermedio = new PermisoIntermedio("C-0002");
        assertThrows(ValidacionException.class, () -> intermedio.setNoches(4));
        PermisoProfesional profesional = new PermisoProfesional("AP-0002");
        assertThrows(ValidacionException.class, () -> profesional.setDiasExpedicion(0));
    }

    @Test
    void todoPermisoNuevoComienzaRegistrado() {
        assertEquals(EstadoPermiso.REGISTRADO, new PermisoProfesional("AP-0004").getEstado());
    }

    @Test
    void exigeRevisionDeEquipoParaEstarEnSendero() {
        PermisoIntermedio permiso = new PermisoIntermedio("C-0003");
        permiso.setFechaIngreso(java.time.LocalDate.now());
        permiso.setCantidadPersonas(2);
        permiso.setGuardaparque("Paula Cifuentes");
        permiso.setTurno(Turno.MANANA);
        permiso.setNoches(1);
        permiso.setCamping(Camping.A);
        permiso.setVisitante(new Visitante("15234876-2", "Camila Fuentes Rojas", "912345678"));
        permiso.setEstado(EstadoPermiso.EN_SENDERO);
        assertThrows(ValidacionException.class, permiso::validar);
        permiso.setEquipoRevisado(true);
        permiso.validar();
    }

    @Test
    void estadoAvanzaEnOrdenYExigeRevisionDeEquipo() {
        PermisoIntermedio permiso = new PermisoIntermedio("C-0005");
        assertEquals(EstadoPermiso.REGISTRADO, permiso.getEstado());
        assertThrows(ReglaNegocioException.class, permiso::avanzarEstado);
        permiso.setEquipoRevisado(true);
        permiso.avanzarEstado();
        assertEquals(EstadoPermiso.EN_SENDERO, permiso.getEstado());
        permiso.avanzarEstado();
        assertEquals(EstadoPermiso.RETORNADO, permiso.getEstado());
        assertThrows(ReglaNegocioException.class, permiso::avanzarEstado);
    }

    @Test
    void noPermiteSaltarEstados() {
        PermisoPrincipiante permiso = new PermisoPrincipiante("ED-0005");
        assertThrows(ReglaNegocioException.class, () -> permiso.cambiarEstado(EstadoPermiso.RETORNADO));
        permiso.cambiarEstado(EstadoPermiso.EN_SENDERO);
        assertEquals(EstadoPermiso.EN_SENDERO, permiso.getEstado());
    }
}
