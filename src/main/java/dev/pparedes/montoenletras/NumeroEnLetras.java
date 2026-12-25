package dev.pparedes.montoenletras;

/**
 * Spells whole numbers from 0 to 999,999,999,999 in Spanish (lowercase, with accents).
 *
 * <pre>{@code
 * NumeroEnLetras.convertir(1118);                          // "mil ciento dieciocho"
 * NumeroEnLetras.convertir(21, Concordancia.MASCULINO);    // "veintiún"
 * NumeroEnLetras.convertir(200, Concordancia.FEMENINO);    // "doscientas"
 * }</pre>
 *
 * Stateless and thread-safe.
 */
public final class NumeroEnLetras {

    /** Largest supported value: 999,999,999,999 (just under one "billón"). */
    public static final long MAXIMO = 999_999_999_999L;

    private static final String[] UNIDADES_HASTA_VEINTINUEVE = {
            "cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
            "diez", "once", "doce", "trece", "catorce", "quince",
            "dieciséis", "diecisiete", "dieciocho", "diecinueve",
            "veinte", "veintiuno", "veintidós", "veintitrés", "veinticuatro", "veinticinco",
            "veintiséis", "veintisiete", "veintiocho", "veintinueve"
    };

    private static final String[] DECENAS = {
            "", "", "", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"
    };

    private static final String[] CENTENAS = {
            "", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos",
            "seiscientos", "setecientos", "ochocientos", "novecientos"
    };

    private NumeroEnLetras() {
    }

    /** Spells {@code numero} in its standalone (cardinal) form. */
    public static String convertir(long numero) {
        return convertir(numero, Concordancia.CARDINAL);
    }

    /**
     * Spells {@code numero} using the given agreement for the trailing "uno".
     *
     * @throws IllegalArgumentException if {@code numero} is negative or greater than {@link #MAXIMO}
     */
    public static String convertir(long numero, Concordancia concordancia) {
        if (concordancia == null) {
            throw new NullPointerException("concordancia must not be null");
        }
        if (numero < 0 || numero > MAXIMO) {
            throw new IllegalArgumentException(
                    "numero must be between 0 and " + MAXIMO + " but was " + numero);
        }
        if (numero == 0) {
            return "cero";
        }
        int millones = (int) (numero / 1_000_000);
        int resto = (int) (numero % 1_000_000);

        StringBuilder sb = new StringBuilder();
        if (millones == 1) {
            sb.append("un millón");
        } else if (millones > 1) {
            // "millón" is a masculine noun: always apocopated ("veintiún millones")
            sb.append(hastaUnMillon(millones, Concordancia.MASCULINO)).append(" millones");
        }
        if (resto > 0) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(hastaUnMillon(resto, concordancia));
        }
        return sb.toString();
    }

    /** 1..999,999 */
    private static String hastaUnMillon(int n, Concordancia concordancia) {
        int miles = n / 1000;
        int unidades = n % 1000;
        StringBuilder sb = new StringBuilder();
        if (miles == 1) {
            sb.append("mil");
        } else if (miles > 1) {
            // The thousands group keeps feminine hundreds ("doscientas mil cuotas")
            // but always apocopates a trailing one ("veintiún mil").
            Concordancia milesConcordancia = concordancia == Concordancia.FEMENINO
                    ? Concordancia.FEMENINO : Concordancia.MASCULINO;
            sb.append(hastaMil(miles, milesConcordancia, true)).append(" mil");
        }
        if (unidades > 0) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(hastaMil(unidades, concordancia, false));
        }
        return sb.toString();
    }

    /** 1..999 */
    private static String hastaMil(int n, Concordancia concordancia, boolean anteMil) {
        if (n == 100) {
            return "cien";
        }
        int centenas = n / 100;
        int resto = n % 100;
        StringBuilder sb = new StringBuilder();
        if (centenas > 0) {
            String centena = CENTENAS[centenas];
            if (concordancia == Concordancia.FEMENINO && centenas > 1) {
                centena = centena.substring(0, centena.length() - 2) + "as";
            }
            sb.append(centena);
        }
        if (resto > 0) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(hastaCien(resto, anteMil ? Concordancia.MASCULINO : concordancia));
        }
        return sb.toString();
    }

    /** 1..99 */
    private static String hastaCien(int n, Concordancia concordancia) {
        if (n < 30) {
            return conUno(UNIDADES_HASTA_VEINTINUEVE[n], n % 10 == 1 && n != 11, concordancia);
        }
        int decena = n / 10;
        int unidad = n % 10;
        if (unidad == 0) {
            return DECENAS[decena];
        }
        return DECENAS[decena] + " y " + conUno(UNIDADES_HASTA_VEINTINUEVE[unidad], unidad == 1, concordancia);
    }

    private static String conUno(String palabra, boolean terminaEnUno, Concordancia concordancia) {
        if (!terminaEnUno) {
            return palabra;
        }
        String base = palabra.substring(0, palabra.length() - 3); // strip "uno"
        return switch (concordancia) {
            case CARDINAL -> palabra;
            case FEMENINO -> base + "una";
            case MASCULINO -> base.isEmpty() ? "un" : base + "ún"; // "un", "veintiún"
        };
    }
}
