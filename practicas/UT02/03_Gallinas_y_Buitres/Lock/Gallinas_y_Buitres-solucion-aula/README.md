# Gallinas y buitres — Copia de la solución del aula

Proyecto `GallinasBuitre202526`, descarga del 2026-10-28. Ocho `.java` literales
de la fuente de Obsidian; utiliza `ReentrantLock` y parada del granjero.
[Enunciado](../../Enunciado.md) · [Tu versión Lock](../Gallinas_y_Buitres/)
· [Tu versión semáforos](../../Semaforos/Gallinas_y_Buitres_con_Semaforos/)

JDK 17+. Compilar los ocho `.java` de `src/gallinasbuitre202526/` con UTF-8 y
`--release 17 -d RUTA_TEMPORAL`. Ejecutar:
`java -cp RUTA_TEMPORAL gallinasbuitre202526.GallinasBuitre202526`.
La intervención del granjero se produce tras unos siete segundos; no se exige
una secuencia fija de animales.

Referencia crítica: los pesos de las pulardas no respetan el rango del enunciado;
tras el cierre, `sacarHuevo()` puede devolver `null` y algunos consumidores lo
desreferencian. Una ejecución correcta no descarta esa carrera. No se alteran
estas líneas para que el original parezca corregido.
