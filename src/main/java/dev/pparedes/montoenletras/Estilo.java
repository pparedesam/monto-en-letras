package dev.pparedes.montoenletras;

/** Output layout. */
public enum Estilo {

    /**
     * Invoice / check legend: uppercase, cents as a fraction and the currency in plural,
     * e.g. {@code "MIL CIENTO DIECIOCHO CON 50/100 SOLES"}.
     */
    FACTURA,

    /**
     * Running text for contracts and letters: lowercase, cents in words and every noun agreeing
     * with its number, e.g. {@code "un sol con cincuenta céntimos"}, {@code "un millón de soles"}.
     */
    TEXTO
}
