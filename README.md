# monto-en-letras

Zero-dependency Java 17 library that writes money amounts in Spanish words for invoices, checks and contracts: `1118.50` → `MIL CIENTO DIECIOCHO CON 50/100 SOLES`.

[![CI](https://github.com/pparedesam/monto-en-letras/actions/workflows/ci.yml/badge.svg)](https://github.com/pparedesam/monto-en-letras/actions/workflows/ci.yml)
[![JitPack](https://jitpack.io/v/pparedesam/monto-en-letras.svg)](https://jitpack.io/#pparedesam/monto-en-letras)
![Java](https://img.shields.io/badge/Java-17-orange)
![Dependencies](https://img.shields.io/badge/runtime%20dependencies-0-brightgreen)
![License](https://img.shields.io/badge/license-MIT-blue)

## Problem

Electronic invoices in Peru carry the total in words (the "SON:" legend, catalog 52 code 1000 in UBL 2.1), and so do checks, promissory notes and loan contracts. Most codebases copy an old snippet that prints "UN MIL", "VEINTIUNO SOLES" or "CIENTO MIL", and nobody notices until a customer or an auditor does.

## Key decisions

1. **Grammar is encoded, not patched.** Agreement of "uno" is an explicit `Concordancia` (`CARDINAL` "veintiuno", `MASCULINO` "veintiún", `FEMENINO` "veintiuna"), while thousands and millions follow fixed rules: "mil" never "un mil", "veintiún mil", "un millón" / "dos millones", "mil millones", "un millón **de** soles".
2. **Two output styles for two real documents.** `FACTURA` is the uppercase invoice legend with cents as `xx/100` and the currency in plural; `TEXTO` is contract prose where every noun agrees: "un sol con un céntimo", "veintiún dólares americanos".
3. **Money is `BigDecimal`, rounded HALF_UP to cents once, at the boundary.** No `double` overload; `1118.505` becomes `1118.51` before anything is spelled, and the range check (0 to 999,999,999,999.99) runs on the rounded value.
4. **Legacy-friendly output.** `sinTildes()` strips accents for fixed-width printers and old core-banking screens that cannot store `Ó` or `Ú`.
5. **Immutable value object, zero dependencies.** Thread-safe, `equals` by value, JUnit 5 only in test scope; 140+ parameterized cases cover every irregular word (dieciséis, veintidós, quinientos, setecientos, novecientos, cien vs ciento).

## Architecture

```mermaid
flowchart LR
    U[BigDecimal + Moneda] --> M[MontoEnLetras<br/>round HALF_UP, validate]
    M -->|estilo FACTURA / TEXTO| R[render]
    R --> N[NumeroEnLetras<br/>0..999,999,999,999]
    N --> C[Concordancia<br/>uno / un / una]
    R --> Mo[Moneda<br/>singular / plural / céntimos]
    R -->|sinTildes| O[String]
```

## Run it

Add JitPack and the dependency:

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.pparedesam</groupId>
    <artifactId>monto-en-letras</artifactId>
    <version>v1.0.0</version>
</dependency>
```

Gradle: `implementation 'com.github.pparedesam:monto-en-letras:v1.0.0'`

```java
MontoEnLetras.of(new BigDecimal("1118.50"), Moneda.PEN).toString();
// MIL CIENTO DIECIOCHO CON 50/100 SOLES

MontoEnLetras.of(new BigDecimal("21000"), Moneda.USD).toString();
// VEINTIÚN MIL CON 00/100 DÓLARES AMERICANOS

MontoEnLetras.of(new BigDecimal("1.50"), Moneda.PEN).estilo(Estilo.TEXTO).toString();
// un sol con cincuenta céntimos

MontoEnLetras.of(new BigDecimal("1000000"), Moneda.EUR).estilo(Estilo.TEXTO).toString();
// un millón de euros

MontoEnLetras.of("1000000", Moneda.USD).sinTildes().toString();
// UN MILLON CON 00/100 DOLARES AMERICANOS

NumeroEnLetras.convertir(200, Concordancia.FEMENINO);   // doscientas (cuotas)
```

Build and test locally:

```bash
mvn -B verify
```

## Tech stack

Java 17 · Maven · JUnit 5 (parameterized tests) · GitHub Actions · JitPack

## What I'd add next

- Configurable connector and prefix for other legends ("SON: ... Y 50/100", "SON: ... CON 50 CÉNTIMOS").
- More currencies through a small `Moneda` SPI (COP, MXN, CLP without cents).
- English output for USD-denominated contracts and checks.
