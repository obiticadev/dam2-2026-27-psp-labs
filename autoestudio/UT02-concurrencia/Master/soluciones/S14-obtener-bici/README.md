# Solución razonada S14 · obtenerBici

```java
public ResultadoPrestamo obtenerBici() {
    ResultadoPrestamo resultado = null;
    while (resultado == null) {
        if (cierre.estaCerrado()) {
            resultado = ResultadoPrestamo.CERRADO;
        } else {
            boolean conseguida = false;
            boolean quedanBicis;
            semaforoBicis.acquireUninterruptibly();
            quedanBicis = bicis > 0;
            if (quedanBicis) {
                if (semaforoBicis.tryAcquire(permisos - 1)) {
                    bicis--;
                    conseguida = true;
                    semaforoBicis.release(permisos - 1);
                }
            }
            semaforoBicis.release();
            if (conseguida) {
                resultado = ResultadoPrestamo.BICI;
            } else if (!quedanBicis) {
                if (patinetes.prestar()) {
                    resultado = ResultadoPrestamo.PATINETE;
                } else {
                    Pausa.dormir(PAUSA_REINTENTO_MS);
                }
            } else {
                Pausa.dormir(PAUSA_REINTENTO_MS);
            }
        }
    }
    return resultado;
}
```

## Razonamiento

- **Separar permisos y decisiones.** Primero el bloque corto con permisos; después,
  sin ninguno, se decide con dos `boolean` locales. Así no se duerme ni se llama a otro
  recurso con permisos de bicis.
- **`quedanBicis` después de liberar.** Es una lectura antigua, pero solo sirve para
  **elegir el camino**, no para modificar `bicis`. Lo que haya pasado en las bicis
  después de soltar se verá en la siguiente vuelta.
- **Ocupado ≠ vacío.** Si quedaban bicis y falló el intento, solo se reintenta. El
  mutante `alternativa-si-ocupado` gasta un patinete teniendo una bici disponible.
- **Cierre en cada vuelta.** El mutante `ignora-cierre` nunca termina si no hay transporte.

## Comparación con `obtenerArmaCargada` (30Nov)

| 30Nov | S14 |
|---|---|
| `haTerminado()` con `semaphoreTiempo` | `cierre.estaCerrado()` |
| `quedanPistolas && tryAcquire(NUM_PERMISOS - 1)` | dos `if` anidados (equivalente: `&&` evalúa primero la condición) |
| `try { … } finally { release(NUM_PERMISOS) }` | `release(N-1)` + `release()` |
| reintento inmediato si está ocupado | pausa de 50 ms sin permisos |
| tras la pistola: `dormir` y volver a mirar el fin → `JUEGO_TERMINADO` | aquí: `BICI` (el contrato de S16 trata ese caso) |

En 30Nov, si el juego termina después de retirar la pistola, la pistola se pierde: ni
se devuelve ni se usa. Es una decisión de contrato que conviene escribir explícitamente (S16).
Además, su `dormir(long ms)` usa `Duration.ofSeconds(ms)`: con 1000–2000 duerme más de
16 minutos (S28).
