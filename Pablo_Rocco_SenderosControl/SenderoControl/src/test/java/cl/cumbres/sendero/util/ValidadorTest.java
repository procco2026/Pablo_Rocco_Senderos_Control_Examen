package cl.cumbres.sendero.util;

import cl.cumbres.sendero.model.ValidacionException;
import cl.cumbres.sendero.model.Zona;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorTest {
    @Test
    void aceptaRutValidoConOSinPuntos() {
        assertEquals("15234876-2", Validador.rut("15.234.876-2"));
        assertEquals("18765432-7", Validador.rut("18765432-7"));
        assertEquals("21227157-9", Validador.rut("21227157-9"));
    }

    @Test
    void rechazaRutConFormatoIncorrecto() {
        assertThrows(ValidacionException.class, () -> Validador.rut("152348762"));
        assertThrows(ValidacionException.class, () -> Validador.rut("abc"));
    }

    @Test
    void validaTelefonoDeNueveDigitos() {
        assertEquals("912345678", Validador.telefono("912345678"));
        assertThrows(ValidacionException.class, () -> Validador.telefono("12345"));
    }

    @Test
    void validaFormatoDeCodigo() {
        assertEquals("AP-0203", Validador.codigo("ap-0203", Zona.PROFESIONAL));
        assertThrows(ValidacionException.class, () -> Validador.codigo("X-0001", null));
        assertThrows(ValidacionException.class, () -> Validador.codigo("", Zona.INTERMEDIA));
    }

    @Test
    void validaFechaDeIngresoDentroDeSesentaDias() {
        LocalDate hoy = LocalDate.now();
        assertEquals(hoy, Validador.fechaIngreso(hoy));
        assertEquals(hoy.plusDays(60), Validador.fechaIngreso(hoy.plusDays(60)));
        assertThrows(ValidacionException.class, () -> Validador.fechaIngreso(hoy.minusDays(1)));
        assertThrows(ValidacionException.class, () -> Validador.fechaIngreso(hoy.plusDays(61)));
    }

    @Test
    void validaEnterosYRangos() {
        assertEquals(5, Validador.entero(" 5 ", "personas"));
        assertThrows(ValidacionException.class, () -> Validador.entero("cinco", "personas"));
        assertThrows(ValidacionException.class, () -> Validador.rango(0, 1, 12, "personas"));
    }

    @Test
    void formateaMonedaChilena() {
        assertEquals("$61.000", FormatoUtil.moneda(61_000));
    }
}
