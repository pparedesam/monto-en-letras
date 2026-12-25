package dev.pparedes.montoenletras;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumeroEnLetrasTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "0            | cero",
            "1            | uno",
            "2            | dos",
            "9            | nueve",
            "10           | diez",
            "11           | once",
            "15           | quince",
            "16           | dieciséis",
            "17           | diecisiete",
            "19           | diecinueve",
            "20           | veinte",
            "21           | veintiuno",
            "22           | veintidós",
            "23           | veintitrés",
            "26           | veintiséis",
            "29           | veintinueve",
            "30           | treinta",
            "31           | treinta y uno",
            "45           | cuarenta y cinco",
            "99           | noventa y nueve",
            "100          | cien",
            "101          | ciento uno",
            "111          | ciento once",
            "116          | ciento dieciséis",
            "121          | ciento veintiuno",
            "199          | ciento noventa y nueve",
            "200          | doscientos",
            "300          | trescientos",
            "400          | cuatrocientos",
            "500          | quinientos",
            "555          | quinientos cincuenta y cinco",
            "600          | seiscientos",
            "700          | setecientos",
            "777          | setecientos setenta y siete",
            "800          | ochocientos",
            "900          | novecientos",
            "999          | novecientos noventa y nueve",
            "1000         | mil",
            "1001         | mil uno",
            "1100         | mil cien",
            "1118         | mil ciento dieciocho",
            "2000         | dos mil",
            "21000        | veintiún mil",
            "21021        | veintiún mil veintiuno",
            "31000        | treinta y un mil",
            "100000       | cien mil",
            "101000       | ciento un mil",
            "500500       | quinientos mil quinientos",
            "999999       | novecientos noventa y nueve mil novecientos noventa y nueve",
            "1000000      | un millón",
            "1000001      | un millón uno",
            "1100000      | un millón cien mil",
            "2000000      | dos millones",
            "21000000     | veintiún millones",
            "100000000    | cien millones",
            "1000000000   | mil millones",
            "1001000000   | mil un millones",
            "2500000000   | dos mil quinientos millones",
            "21000000000  | veintiún mil millones",
            "999999999999 | novecientos noventa y nueve mil novecientos noventa y nueve millones novecientos noventa y nueve mil novecientos noventa y nueve",
    })
    void spellsCardinalNumbers(long numero, String esperado) {
        assertEquals(esperado, NumeroEnLetras.convertir(numero));
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource(delimiter = '|', value = {
            "1      | MASCULINO | un",
            "1      | FEMENINO  | una",
            "21     | MASCULINO | veintiún",
            "21     | FEMENINO  | veintiuna",
            "41     | MASCULINO | cuarenta y un",
            "41     | FEMENINO  | cuarenta y una",
            "11     | MASCULINO | once",
            "200    | FEMENINO  | doscientas",
            "501    | FEMENINO  | quinientas una",
            "900    | FEMENINO  | novecientas",
            "100    | FEMENINO  | cien",
            "101    | FEMENINO  | ciento una",
            "200000 | FEMENINO  | doscientas mil",
            "21001  | FEMENINO  | veintiún mil una",
            "2000000| FEMENINO  | dos millones",
            "300000000 | FEMENINO | trescientos millones",
    })
    void appliesAgreement(long numero, Concordancia concordancia, String esperado) {
        assertEquals(esperado, NumeroEnLetras.convertir(numero, concordancia));
    }

    @Test
    void neverSaysUnMil() {
        for (long n = 1000; n < 2000; n += 37) {
            assertFalse(NumeroEnLetras.convertir(n, Concordancia.MASCULINO).startsWith("un mil"), "n=" + n);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, -1_000, 1_000_000_000_000L, Long.MAX_VALUE, Long.MIN_VALUE})
    void rejectsOutOfRange(long numero) {
        assertThrows(IllegalArgumentException.class, () -> NumeroEnLetras.convertir(numero));
    }

    @Test
    void rejectsNullAgreement() {
        assertThrows(NullPointerException.class, () -> NumeroEnLetras.convertir(1, null));
    }
}
