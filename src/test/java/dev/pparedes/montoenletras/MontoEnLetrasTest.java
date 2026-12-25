package dev.pparedes.montoenletras;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MontoEnLetrasTest {

    @Test
    void readmeExample() {
        assertEquals("MIL CIENTO DIECIOCHO CON 50/100 SOLES",
                MontoEnLetras.of(new BigDecimal("1118.50"), Moneda.PEN).toString());
    }

    @Nested
    class Factura {

        @ParameterizedTest(name = "{0} {1} -> {2}")
        @CsvSource(delimiter = '|', value = {
                "0              | PEN | CERO CON 00/100 SOLES",
                "0.5            | PEN | CERO CON 50/100 SOLES",
                "1              | PEN | UNO CON 00/100 SOLES",
                "1.01           | USD | UNO CON 01/100 DÓLARES AMERICANOS",
                "16.16          | PEN | DIECISÉIS CON 16/100 SOLES",
                "21             | EUR | VEINTIUNO CON 00/100 EUROS",
                "100            | PEN | CIEN CON 00/100 SOLES",
                "150.75         | USD | CIENTO CINCUENTA CON 75/100 DÓLARES AMERICANOS",
                "1000           | PEN | MIL CON 00/100 SOLES",
                "21000          | PEN | VEINTIÚN MIL CON 00/100 SOLES",
                "1000000        | PEN | UN MILLÓN CON 00/100 SOLES",
                "2000000.99     | EUR | DOS MILLONES CON 99/100 EUROS",
                "1000000000     | USD | MIL MILLONES CON 00/100 DÓLARES AMERICANOS",
                "999999999999.99| PEN | NOVECIENTOS NOVENTA Y NUEVE MIL NOVECIENTOS NOVENTA Y NUEVE MILLONES NOVECIENTOS NOVENTA Y NUEVE MIL NOVECIENTOS NOVENTA Y NUEVE CON 99/100 SOLES",
        })
        void rendersInvoiceLegend(String monto, Moneda moneda, String esperado) {
            assertEquals(esperado, MontoEnLetras.of(new BigDecimal(monto), moneda).toString());
        }
    }

    @Nested
    class Texto {

        @ParameterizedTest(name = "{0} {1} -> {2}")
        @CsvSource(delimiter = '|', value = {
                "0          | PEN | cero soles",
                "0.01       | PEN | un céntimo",
                "0.50       | PEN | cincuenta céntimos",
                "1          | PEN | un sol",
                "1          | USD | un dólar americano",
                "1          | EUR | un euro",
                "1.50       | PEN | un sol con cincuenta céntimos",
                "2          | PEN | dos soles",
                "2.01       | USD | dos dólares americanos con un centavo",
                "21         | PEN | veintiún soles",
                "21.21      | EUR | veintiún euros con veintiún céntimos",
                "31         | USD | treinta y un dólares americanos",
                "101        | PEN | ciento un soles",
                "1118.50    | PEN | mil ciento dieciocho soles con cincuenta céntimos",
                "1000000    | PEN | un millón de soles",
                "1000000.10 | USD | un millón de dólares americanos con diez centavos",
                "1000100    | PEN | un millón cien soles",
                "3000000000 | EUR | tres mil millones de euros",
        })
        void rendersRunningText(String monto, Moneda moneda, String esperado) {
            assertEquals(esperado, MontoEnLetras.of(new BigDecimal(monto), moneda).estilo(Estilo.TEXTO).toString());
        }
    }

    @Nested
    class Rounding {

        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource(delimiter = '|', value = {
                "10.005  | DIEZ CON 01/100 SOLES",
                "10.004  | DIEZ CON 00/100 SOLES",
                "10.994  | DIEZ CON 99/100 SOLES",
                "10.995  | ONCE CON 00/100 SOLES",
                "-0.004  | CERO CON 00/100 SOLES",
                "999999999999.994 | NOVECIENTOS NOVENTA Y NUEVE MIL NOVECIENTOS NOVENTA Y NUEVE MILLONES NOVECIENTOS NOVENTA Y NUEVE MIL NOVECIENTOS NOVENTA Y NUEVE CON 99/100 SOLES",
        })
        void roundsHalfUpToCents(String monto, String esperado) {
            assertEquals(esperado, MontoEnLetras.of(new BigDecimal(monto), Moneda.PEN).toString());
        }

        @Test
        void exposesRoundedParts() {
            MontoEnLetras m = MontoEnLetras.of(new BigDecimal("1118.505"), Moneda.PEN);
            assertEquals(new BigDecimal("1118.51"), m.monto());
            assertEquals(1118, m.entero());
            assertEquals(51, m.centimos());
        }
    }

    @Nested
    class SinTildes {

        @ParameterizedTest(name = "{0} {1} {2} -> {3}")
        @CsvSource(delimiter = '|', value = {
                "1000000 | USD | FACTURA | UN MILLON CON 00/100 DOLARES AMERICANOS",
                "16      | PEN | FACTURA | DIECISEIS CON 00/100 SOLES",
                "22.23   | PEN | FACTURA | VEINTIDOS CON 23/100 SOLES",
                "21.01   | PEN | TEXTO   | veintiun soles con un centimo",
                "1       | USD | TEXTO   | un dolar americano",
        })
        void stripsAccents(String monto, Moneda moneda, Estilo estilo, String esperado) {
            assertEquals(esperado, MontoEnLetras.of(new BigDecimal(monto), moneda).estilo(estilo).sinTildes().toString());
        }
    }

    @Nested
    class Validation {

        @ParameterizedTest
        @ValueSource(strings = {"-0.01", "-1", "1000000000000", "999999999999.995", "1E+15"})
        void rejectsOutOfRangeAmounts(String monto) {
            assertThrows(IllegalArgumentException.class, () -> MontoEnLetras.of(new BigDecimal(monto), Moneda.PEN));
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "abc", "1,000.00", "12.3.4"})
        void rejectsUnparseableText(String monto) {
            assertThrows(IllegalArgumentException.class, () -> MontoEnLetras.of(monto, Moneda.PEN));
        }

        @Test
        void parsesPlainText() {
            assertEquals("MIL CIENTO DIECIOCHO CON 50/100 SOLES", MontoEnLetras.of(" 1118.5 ", Moneda.PEN).toString());
        }

        @Test
        void rejectsNulls() {
            assertThrows(NullPointerException.class, () -> MontoEnLetras.of((BigDecimal) null, Moneda.PEN));
            assertThrows(NullPointerException.class, () -> MontoEnLetras.of((String) null, Moneda.PEN));
            assertThrows(NullPointerException.class, () -> MontoEnLetras.of(BigDecimal.ONE, null));
            assertThrows(NullPointerException.class, () -> MontoEnLetras.of(BigDecimal.ONE, Moneda.PEN).estilo(null));
        }
    }

    @Nested
    class Currency {

        @ParameterizedTest
        @CsvSource({"pen, PEN", " usd , USD", "EUR, EUR"})
        void resolvesIsoCodes(String codigo, Moneda esperada) {
            assertEquals(esperada, Moneda.deCodigo(codigo));
        }

        @Test
        void rejectsUnknownCode() {
            assertThrows(IllegalArgumentException.class, () -> Moneda.deCodigo("GBP"));
        }
    }

    @Test
    void isAValueObject() {
        MontoEnLetras a = MontoEnLetras.of(new BigDecimal("10.5"), Moneda.PEN);
        MontoEnLetras b = MontoEnLetras.of(new BigDecimal("10.50"), Moneda.PEN);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, a.estilo(Estilo.TEXTO));
        assertNotEquals(a, a.sinTildes());
    }
}
