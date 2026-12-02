# Pistas S11

<details><summary>Pista 1 · pregunta guía</summary>

¿Cuántas decisiones hay? Primero «¿tiene sentido modificar?» (condición) y después
«¿puedo modificar ahora?» (intento). ¿Qué resultado corresponde a cada «no»?
</details>

<details><summary>Pista 2 · decisiones</summary>

```
acquire 1
├─ condición falsa ............................ LLENO/VACIO
└─ condición cierta
   ├─ tryAcquire(N-1) cierto → modificar, release(N-1) → HECHO
   └─ falso ...................................... OCUPADO
release 1 (común a todos)
```
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
if (unidades < capacidad) {
    if (semaforo.tryAcquire(permisos - 1)) {
        // modificar y devolver los N-1
    } else {
        // OCUPADO
    }
}
```
</details>
