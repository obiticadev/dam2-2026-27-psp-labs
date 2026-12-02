# Solución razonada S29 · Un contrato, tres mecanismos

El código está en `src/estudio/s29/`.

## Lo que cambia y lo que no

- **No cambia:** el orden de decisiones (cerrado → lleno → asignar) y el resultado visible.
- **Cambia:**
  - Lock: `lock`/`try`/`finally`.
  - Monitor: `synchronized (this)`.
  - Semáforo: aparece un estado interno, **ocupado**, que no forma parte del contrato.
    Se resuelve dentro del método con un bucle de reintento. Si se tradujera a `LLENO`
    (mutante), quien llama creería que no hay taquillas cuando sí las hay.

## ¿Por qué el semáforo tiene ese estado?

Porque elige **no esperar** los N−1 (esperarlos teniendo 1 interbloquearía). Lock y
monitor esperan la exclusión completa de una vez y nunca están «a medias».

## Variante (esperar si está lleno)

El monitor es el más directo: `while (!cerrado && libres == 0) wait();` y `notifyAll()`
en `liberar` y `cerrar`. Con Lock harían falta `Condition`, que quedan fuera del
recorrido. Con semáforos habría que reintentar con pausas, como en S14.
