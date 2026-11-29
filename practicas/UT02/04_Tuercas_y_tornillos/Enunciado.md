# Enunciado del aula — Tuercas y tornillos

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

### 02e06 Tuercas y tornillos

*Archivo: `02e06_TuercasYtornillos (2).pdf`. Encabezado: «DAM2. PSP. Curso 2013-14 · Primera Evaluación · 2013-12-02». Baremación: programa: 8 puntos; cuestiones: 2 puntos. (La hoja no incluye las cuestiones.)*

**Programa.**

1. En una fábrica de tornillería se hacen tuercas y tornillos. Trabajan cinco tornilleros y un contable. Hay una caja.

   En la caja caben 25 blisters. Los blister se meten de uno en uno, es una tarea exclusiva.

   En cada blister caben 100 unidades (tuercas o tornillos). Cada blister está etiquetado con un nombre (tuerca o tornillo), un precio, y un tamaño de tuerca o de tornillo ( diámetro y una longitud).

   Las tuercas o tornillos tienen un número entero, indica un orden secuencial. La fabricación conlleva un tiempo aleatorio.

   Los tornilleros son los encargados de hacer tornillos y tuercas y los colocan en blisters. El blister es etiquetado con un nombre (tuerca o tornillo), un precio , un diámetro y una longitud. Y finalmente es metido en la caja. La caja puede contener blisters con tuercas o con tornillos fabricados por distintos tornilleros. Cada blister es llenado por un tornillero y antes de iniciar el llenado del blister ha de saber si hay sitio en la caja para meterlo. El tornillero finaliza escribiendo el número de blister que ha metido en la caja.

   El contable espera hasta el final de la jornada para calcular el importe de la tornillería fabricada. Los tornilleros trabajan hasta llenar la caja. Entonces el contable calcula el importe total de la caja y finaliza.

   El main finaliza después que el contable.

   **V2 . Parada del sistema.**

   Main preguntará al usuario : ¿quieres parar ? , cuando responda – si – lanzará una interrupción a todos los hilos .

