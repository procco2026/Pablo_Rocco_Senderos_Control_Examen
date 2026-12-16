package cl.cumbres.sendero.util;

import cl.cumbres.sendero.model.Permiso;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class FormatoUtil {
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final DecimalFormat FORMATO_MONEDA;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        FORMATO_MONEDA = new DecimalFormat("$#,##0", simbolos);
    }

    private FormatoUtil() {
    }

    public static String moneda(long valor) {
        return FORMATO_MONEDA.format(valor);
    }

    public static String moneda(Permiso permiso) {
        return moneda(permiso.calcularValor());
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }
}
