# 07 · Elegir mecanismo y diagnosticar

Sesiones: [S18](../talleres/S18-mutex-frente-a-n/README.md) · [S26](../talleres/S26-lock-frente-a-monitor/README.md) ·
[S28](../talleres/S28-diagnostico-30nov/README.md) · [S29](../talleres/S29-un-contrato-tres-mecanismos/README.md)

## ¿Qué pide el enunciado?

| El enunciado dice… | Mecanismo natural |
|---|---|
| Muchos leen un estado y uno lo cambia | semáforo de N (lectura 1 / escritura N) |
| Si no puede, que vuelva más tarde | `tryAcquire` / `tryLock` + reintento fuera |
| Que espere dormido hasta que haya hueco/dato | `synchronized` + `wait`/`notifyAll` |
| Exclusión simple | `Semaphore(1)`, `ReentrantLock` o `synchronized` |
| «Solo semáforos», «solo locks»… | el que pidan: el contrato no cambia |

## Lista de diagnóstico

1. ¿Qué permisos/cerrojos tengo en **cada línea**?
2. ¿Cada `release`/`unlock` está en la rama de su adquisición y una sola vez?
3. ¿Duermo con algo que otros necesitan?
4. ¿Uso un dato leído antes de soltar el permiso para **modificar**?
5. ¿Distingo ocupado, vacío y cerrado?
6. ¿Todos los métodos adquieren en el mismo orden?
7. ¿`while` alrededor de cada `wait`? ¿Hay un `notifyAll` para cada condición de salida?
8. ¿Las constantes de tiempo están en la unidad que espera el método (ms)?

## Observado frente a causa

El verificador informa de lo que **ve** («B quedó BLOCKED mientras A llenaba») y propone
una causa posible. La causa real se confirma leyendo el código. Un test verde significa
«resuelto en los escenarios probados», no «correcto en todas las planificaciones».
