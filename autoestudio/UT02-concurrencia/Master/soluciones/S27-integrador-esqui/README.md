# Solución razonada S27 · Integrador

El código está en `src/estudio/s27/EstacionEsqui.java`.

## Decisiones

- `obtenerEquipo` usa dos `boolean` (`conseguido`, `quedan`) como en S14. La condición
  `!quedan && prestarRaquetas()` aprovecha el cortocircuito: solo pide raquetas si no
  quedaban esquís (mutante `raquetas-si-ocupado`).
- `registrarPuntuacion` es `agregarPuntuacion` de 30Nov con dos cambios: pausa entre
  repeticiones y un `while (repetir)` en lugar de `do/while`. Las dos formas son
  equivalentes; elige la que te resulte más clara.
- El `finally` devuelve el permiso de lectura en los tres recorridos (no supera, guarda,
  repite) sin duplicarlo. La rama de éxito devuelve sus N−1 dentro del `if`.

## Los mutantes que detecta la batería

| Mutante | Diagnóstico |
|---|---|
| `record-tryacquire-y-condicion` | quedan 1 de 10 permisos (se pierden N−1 si no supera) |
| `record-sin-pausa-reteniendo` | se conserva el permiso inicial mientras se reintenta |
| `raquetas-si-ocupado` | se utiliza la alternativa aunque todavía hay existencias |

## ¿Repetir sin pausa es un error?

No rompe el balance ni la exclusión. Pero un hilo que repite sin pausa compite
constantemente por permisos y hace que los demás fallen más a menudo: empeora el
progreso. La pausa sin permisos le da una oportunidad al escritor que tiene que pasar.
