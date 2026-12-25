package dev.pparedes.montoenletras;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/**
 * A money amount rendered in Spanish words.
 *
 * <pre>{@code
 * MontoEnLetras.of(new BigDecimal("1118.50"), Moneda.PEN).toString();
 * // "MIL CIENTO DIECIOCHO CON 50/100 SOLES"
 *
 * MontoEnLetras.of(new BigDecimal("1.50"), Moneda.PEN).estilo(Estilo.TEXTO).toString();
 * // "un sol con cincuenta céntimos"
 *
 * MontoEnLetras.of(new BigDecimal("1000000"), Moneda.USD).sinTildes().toString();
 * // "UN MILLON CON 00/100 DOLARES AMERICANOS"
 * }</pre>
 *
 * Amounts are rounded HALF_UP to cents. Instances are immutable and thread-safe; the
 * {@code estilo}/{@code sinTildes} methods return new instances.
 */
public final class MontoEnLetras {

    /** Largest supported amount: 999,999,999,999.99. */
    public static final BigDecimal MAXIMO = new BigDecimal("999999999999.99");

    private final BigDecimal monto;
    private final Moneda moneda;
    private final Estilo estilo;
    private final boolean conTildes;

    private MontoEnLetras(BigDecimal monto, Moneda moneda, Estilo estilo, boolean conTildes) {
        this.monto = monto;
        this.moneda = moneda;
        this.estilo = estilo;
        this.conTildes = conTildes;
    }

    /**
     * Creates an invoice-style ({@link Estilo#FACTURA}) rendering of {@code monto}.
     *
     * @throws NullPointerException     if any argument is null
     * @throws IllegalArgumentException if the amount, once rounded to cents, is negative or above {@link #MAXIMO}
     */
    public static MontoEnLetras of(BigDecimal monto, Moneda moneda) {
        Objects.requireNonNull(monto, "monto must not be null");
        Objects.requireNonNull(moneda, "moneda must not be null");
        BigDecimal redondeado = monto.setScale(2, RoundingMode.HALF_UP);
        if (redondeado.signum() < 0) {
            throw new IllegalArgumentException("monto must not be negative but was " + monto.toPlainString());
        }
        if (redondeado.compareTo(MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "monto must not exceed " + MAXIMO.toPlainString() + " but was " + monto.toPlainString());
        }
        return new MontoEnLetras(redondeado, moneda, Estilo.FACTURA, true);
    }

    /**
     * Parses a plain decimal string such as {@code "1118.50"} (dot as decimal separator, no grouping).
     *
     * @throws IllegalArgumentException if the text is not a valid decimal number
     */
    public static MontoEnLetras of(String monto, Moneda moneda) {
        Objects.requireNonNull(monto, "monto must not be null");
        try {
            return of(new BigDecimal(monto.trim()), moneda);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("monto is not a valid decimal number: '" + monto + "'", e);
        }
    }

    /** Returns a copy rendered with the given style. */
    public MontoEnLetras estilo(Estilo nuevoEstilo) {
        Objects.requireNonNull(nuevoEstilo, "estilo must not be null");
        return new MontoEnLetras(monto, moneda, nuevoEstilo, conTildes);
    }

    /** Returns a copy without accents ("MILLON", "DOLARES") for legacy systems and fixed-width printers. */
    public MontoEnLetras sinTildes() {
        return new MontoEnLetras(monto, moneda, estilo, false);
    }

    /** The amount rounded to two decimals. */
    public BigDecimal monto() {
        return monto;
    }

    public Moneda moneda() {
        return moneda;
    }

    public Estilo estilo() {
        return estilo;
    }

    /** Whole units of the amount, e.g. 1118 for 1118.50. */
    public long entero() {
        return monto.longValue();
    }

    /** Cents of the amount, 0..99, e.g. 50 for 1118.50. */
    public int centimos() {
        return monto.remainder(BigDecimal.ONE).movePointRight(2).intValue();
    }

    /** The amount in words, according to the configured style and accent option. */
    @Override
    public String toString() {
        String texto = switch (estilo) {
            case FACTURA -> factura();
            case TEXTO -> texto();
        };
        return conTildes ? texto : quitarTildes(texto);
    }

    private String factura() {
        String enLetras = NumeroEnLetras.convertir(entero(), Concordancia.CARDINAL);
        String fraccion = String.format(Locale.ROOT, "%02d/100", centimos());
        return (enLetras + " con " + fraccion + " " + moneda.plural()).toUpperCase(Locale.ROOT);
    }

    private String texto() {
        long entero = entero();
        int centimos = centimos();
        StringBuilder sb = new StringBuilder();
        if (entero > 0 || centimos == 0) {
            sb.append(NumeroEnLetras.convertir(entero, Concordancia.MASCULINO));
            // "un millón de soles", "dos mil millones de soles", but "un millón cien soles"
            if (entero >= 1_000_000 && entero % 1_000_000 == 0) {
                sb.append(" de");
            }
            sb.append(' ').append(moneda.nombre(entero));
        }
        if (centimos > 0) {
            if (!sb.isEmpty()) {
                sb.append(" con ");
            }
            sb.append(NumeroEnLetras.convertir(centimos, Concordancia.MASCULINO))
                    .append(' ')
                    .append(moneda.nombreCentimos(centimos));
        }
        return sb.toString();
    }

    static String quitarTildes(String texto) {
        StringBuilder sb = new StringBuilder(texto.length());
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            sb.append(switch (c) {
                case 'á' -> 'a';
                case 'é' -> 'e';
                case 'í' -> 'i';
                case 'ó' -> 'o';
                case 'ú', 'ü' -> 'u';
                case 'Á' -> 'A';
                case 'É' -> 'E';
                case 'Í' -> 'I';
                case 'Ó' -> 'O';
                case 'Ú', 'Ü' -> 'U';
                default -> c;
            });
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MontoEnLetras other)) {
            return false;
        }
        return monto.equals(other.monto) && moneda == other.moneda
                && estilo == other.estilo && conTildes == other.conTildes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(monto, moneda, estilo, conTildes);
    }
}
