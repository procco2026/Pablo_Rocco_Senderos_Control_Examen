package cl.cumbres.sendero.util;

import cl.cumbres.sendero.model.ValidacionException;
import cl.cumbres.sendero.model.Zona;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Validador {
    public static final int DIAS_MAXIMOS_INGRESO = 60;

    private static final Pattern PATRON_CODIGO = Pattern.compile("^(ED|C|AP)-\\d{4}$");
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private Validador() {
    }

    public static String requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static String texto(String valor, String campo, int minimo, int maximo) {
        String limpio = requerido(valor, campo).replaceAll("\\s+", " ");
        if (limpio.length() < minimo || limpio.length() > maximo) {
            throw new ValidacionException("El campo " + campo + " debe tener entre " + minimo + " y " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static <T> T seleccion(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar " + campo + ".");
        }
        return valor;
    }

    public static int entero(String valor, String campo) {
        String limpio = requerido(valor, campo);
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + campo + " debe ser un número entero.");
        }
    }

    public static int rango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("El campo " + campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static String codigo(String codigo, Zona zona) {
        String limpio = requerido(codigo, "código").toUpperCase();
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("El código debe tener el prefijo de la zona, un guion y 4 dígitos (por ejemplo ED-0015, C-0102 o AP-0203).");
        }
        if (zona != null && !limpio.startsWith(zona.getPrefijo() + "-")) {
            throw new ValidacionException("El código de un permiso de zona " + zona.getNombre().toLowerCase()
                    + " debe comenzar con " + zona.getPrefijo() + "-.");
        }
        return limpio;
    }

    public static String rut(String rut) {
        String limpio = requerido(rut, "RUT").replace(".", "").replace(" ", "").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        return limpio;
    }

    public static String telefono(String telefono) {
        String limpio = requerido(telefono, "teléfono").replace(" ", "");
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos (por ejemplo 912345678).");
        }
        return limpio;
    }

    public static LocalDate fechaIngreso(LocalDate fecha) {
        seleccion(fecha, "la fecha de ingreso");
        LocalDate hoy = LocalDate.now();
        LocalDate maxima = hoy.plusDays(DIAS_MAXIMOS_INGRESO);
        if (fecha.isBefore(hoy) || fecha.isAfter(maxima)) {
            throw new ValidacionException("La fecha de ingreso debe estar entre hoy (" + FormatoUtil.fecha(hoy)
                    + ") y el " + FormatoUtil.fecha(maxima) + ".");
        }
        return fecha;
    }

    public static boolean fechaPermitida(LocalDate fecha) {
        LocalDate hoy = LocalDate.now();
        return fecha != null && !fecha.isBefore(hoy) && !fecha.isAfter(hoy.plusDays(DIAS_MAXIMOS_INGRESO));
    }
}
