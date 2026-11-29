# 08 — Contador y condición de carrera

[UT02](../README.md)

- **Orden en el aula:** 8.º de los ejercicios y ejemplos de la sección «Programación multihilo».
- **Numeración del profesor:** ejemplo, sin número.
- **Actividades del aula:** 171136 «Ejemplo base hilo» · 223175 «sync a nivel de clase».

Cada subcarpeta agrupa las versiones que usan el mismo mecanismo.

| Mecanismo | Versión | Autoría | Qué es |
|---|---|---|---|
| `Sin_sincronizar/` | [Hilos-base-aula](Sin_sincronizar/Hilos-base-aula/README.md) | profesor (aula) | Ejemplo base (171136): suma y resta sin protección; crea hilos sin fin, no ejecutar sin límite |
| `Lock/` | [Ejercicio_2_Hilos_Ejemplo](Lock/Ejercicio_2_Hilos_Ejemplo/README.md) | tuyo | Tu contador con `ReentrantLock` compartido («Ejercicio 2» es tu propio nombre de carpeta) |
| `Synchronized/` | [Synchronized_estatico-aula](Synchronized/Synchronized_estatico-aula/README.md) | profesor (aula) | Contador `static` con el monitor `ClaseA.class` (223175); main infinito |
| `Comparativa_Lock_Semaforos_Synchronized/` | [Contadores-solucion-anadida](Comparativa_Lock_Semaforos_Synchronized/Contadores-solucion-anadida/README.md) | añadida (no oficial) | El mismo contador con `Lock`, `Semaphore(1)` y `synchronized` en un solo programa |

Autoría: **tuyo** = proyecto propio, intacto · **profesor (aula)** = copia literal, con defectos documentados · **añadida** = elaboración para contrastar, no oficial.

`Lock`, semáforo y `synchronized` del contador añadido están en **un solo programa** para compararlos; no se separa en tres carpetas.
