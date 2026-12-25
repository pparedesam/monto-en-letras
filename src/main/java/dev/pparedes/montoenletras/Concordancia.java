package dev.pparedes.montoenletras;

/**
 * How the number "1" (and every number ending in 1, except 11) is spelled.
 *
 * <ul>
 *   <li>{@link #CARDINAL}: standalone counting form, "uno", "veintiuno", "treinta y uno".</li>
 *   <li>{@link #MASCULINO}: apocopated form used before a masculine noun, "un sol", "veintiún soles".</li>
 *   <li>{@link #FEMENINO}: form used before a feminine noun, "una cuota", "doscientas cuotas".</li>
 * </ul>
 *
 * Thousands and millions follow Spanish grammar regardless of this setting:
 * "mil" (never "un mil"), "veintiún mil", "un millón", "doscientos millones".
 */
public enum Concordancia {
    CARDINAL,
    MASCULINO,
    FEMENINO
}
