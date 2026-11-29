# Ejemplo base — Código del aula que no debe lanzarse sin límite

Tres archivos originales de `Hilos`, descarga del 2026-10-28. JDK 17+.
El programa crea hilos en un `while (true)` y modifica un contador compartido
sin exclusión suficiente. Puede agotar los recursos del equipo.

**No se ejecuta en las pruebas.** Se comprueba únicamente que compile y se
analiza el código. La condición de carrera no exige que cada ejecución produzca
un número concreto; que una vez parezca acertar no demuestra corrección.

Para contrastar una versión finita y comprobable:
[Contadores con Lock, Semaphore y synchronized](../../Comparativa_Lock_Semaforos_Synchronized/Contadores-solucion-anadida/README.md).
