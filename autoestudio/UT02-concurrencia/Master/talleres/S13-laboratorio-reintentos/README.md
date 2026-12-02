# S13 · Laboratorio: reintentos que no progresan y lecturas antiguas

Bloque 3 · tryAcquire y N permisos · [Teoría 03](../../teoria/03-tryacquire-y-n-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **laboratorio de errores**: tres métodos compilan y parecen razonables. Cada
uno tiene un fallo clásico del protocolo de N permisos.

## Calentamiento (10 min)

S06 (repaso espaciado): ¿por qué pedir sillas de una en una podía bloquear a dos grupos?
Vas a ver el mismo fenómeno con permisos de lectura.

## Contexto

La despensa de una cocina usa el protocolo de S11: leer con 1 y modificar con N.

## Objetivo de aprendizaje

Diagnosticar **antes** de ejecutar: retener permisos al reintentar, escribir a partir de
una lectura antigua y el `tryAcquire && condición` de los ejercicios del aula.

## Qué reparas — `Despensa.java`

| Método | Síntoma observado en el aula |
|---|---|
| `cogerConReintento()` | con 2 cocineros y N = 2 a veces no termina nunca |
| `reponer(int)` | tras varias reposiciones simultáneas «falta» mercancía |
| `tirarCaducado()` | tras un rato todo se queda parado |

## Contrato

**`ResultadoCoger cogerConReintento()`**: como `retirarConReintento()` de S12. `COGIDO`
o `AGOTADO`. Si está ocupado, suelta su permiso, hace `Pausa.dormir(PAUSA_MS)` y
vuelve a leer.

**`void reponer(int cuanto)`**: suma `cuanto` a `cantidad` con acceso exclusivo. Puede
esperar. Ninguna reposición puede perderse.

**`boolean tirarCaducado()`**: un solo intento, como `sacar()` de S11. `true` si había
unidades y se consiguieron los N; `false` si no había o estaba ocupado. Lo adquirido se
devuelve en todos los recorridos.

## Restricciones

Mantén el protocolo de N permisos y un único `return`. Sin `break` ni `while(true)`.

## Criterios de aceptación

- Con un lector externo, `cogerConReintento` pausa **sin** permisos y no acumula permisos.
- Dos cocineros con N = 2 cogen 10 unidades y terminan.
- **Intercalación forzada:** A lee para reponer 5 y, en su primera liberación, B repone
  3. Con 10 iniciales, el total debe ser 18.
- `tirarCaducado` con la despensa vacía no pierde permisos.

En este taller las pruebas **fallan** hasta que repares.

## Predicción

Con N = 2 y la versión original de `cogerConReintento`, describe el estado de los dos
cocineros cuando no avanzan: ¿qué tiene cada uno y qué intenta conseguir?

## Comprobar

Tarea **PSP: comprobar una sesión → S13**.

## Variante sin copiar

Escribe `reponerHastaMaximo(int maximo)` con el patrón de S11 (leer con 1, ampliar a N
solo si `cantidad < maximo`). Prueba mentalmente las tres recetas de error sobre tu versión.
