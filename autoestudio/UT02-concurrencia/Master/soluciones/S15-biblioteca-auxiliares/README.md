# Solución razonada S15 · Biblioteca

```java
public ResultadoBiblioteca obtenerPortatil() {
    ResultadoBiblioteca resultado = null;
    while (resultado == null) {
        if (haCerrado()) {
            resultado = ResultadoBiblioteca.CERRADA;
        } else {
            IntentoPortatil intento = intentarRetirarPortatil();
            if (intento == IntentoPortatil.RETIRADO) {
                resultado = ResultadoBiblioteca.PORTATIL;
            } else if (intento == IntentoPortatil.AGOTADO && prestarTablet()) {
                resultado = ResultadoBiblioteca.TABLET;
            } else {
                Pausa.dormir(PAUSA_MS);
            }
        }
    }
    return resultado;
}
```

Los auxiliares están en `src/` (`haCerrado` = patrón A; `intentarRetirarPortatil` = `sacar`
de S11 con tres resultados; `prestarTablet` = S03).

## Razonamiento

- **Reparto:** cada auxiliar entra y sale con sus permisos equilibrados. El método
  principal nunca tiene permisos: decide con valores ya calculados. Así es imposible
  dormir con permisos o mezclar recursos.
- **`&&` y cortocircuito:** `intento == AGOTADO && prestarTablet()` solo pide la tablet si
  estaba agotado. Si el orden fuera el contrario, se consumiría una tablet aunque hubiera
  portátiles (mutante `tablet-si-ocupado`). En el patrón de semáforos, el orden de un `&&`
  con efectos secundarios **importa**.
- **Un enum de tres valores** sustituye a los dos `boolean` de S14 (`conseguida`,
  `quedanBicis`): mismo razonamiento, más difícil de equivocar.

## Comparación con S14

Mismo contrato, otra forma. Ninguna es «la buena»: en el examen, la de S14 te deja todo
en un método; la de S15 es más fácil de probar por partes.
