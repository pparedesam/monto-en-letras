package dev.pparedes.montoenletras;

import java.util.Locale;

/**
 * Supported currencies with their Spanish singular/plural names for the unit and the cents.
 * All names are lowercase with accents; casing and accent stripping are applied when rendering.
 */
public enum Moneda {

    PEN("sol", "soles", "céntimo", "céntimos"),
    USD("dólar americano", "dólares americanos", "centavo", "centavos"),
    EUR("euro", "euros", "céntimo", "céntimos");

    private final String singular;
    private final String plural;
    private final String centimoSingular;
    private final String centimoPlural;

    Moneda(String singular, String plural, String centimoSingular, String centimoPlural) {
        this.singular = singular;
        this.plural = plural;
        this.centimoSingular = centimoSingular;
        this.centimoPlural = centimoPlural;
    }

    /** Unit name agreeing with {@code cantidad}: "sol" for 1, "soles" otherwise. */
    public String nombre(long cantidad) {
        return cantidad == 1 ? singular : plural;
    }

    /** Cents name agreeing with {@code cantidad}: "céntimo" for 1, "céntimos" otherwise. */
    public String nombreCentimos(long cantidad) {
        return cantidad == 1 ? centimoSingular : centimoPlural;
    }

    public String singular() {
        return singular;
    }

    public String plural() {
        return plural;
    }

    /** ISO 4217 code, e.g. {@code "PEN"}. */
    public String codigo() {
        return name();
    }

    /**
     * Resolves an ISO 4217 code, case-insensitive.
     *
     * @throws IllegalArgumentException if the code is not supported
     */
    public static Moneda deCodigo(String codigo) {
        if (codigo == null) {
            throw new NullPointerException("codigo must not be null");
        }
        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);
        for (Moneda moneda : values()) {
            if (moneda.name().equals(normalizado)) {
                return moneda;
            }
        }
        throw new IllegalArgumentException("Unsupported currency code: " + codigo);
    }
}
