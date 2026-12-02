# Solución de referencia S30 · Rocódromo

La referencia (`src/estudio/s30/Rocodromo.java`) reparte la lógica así:

- `intentarCogerCuerda()` (privado) → `CONSEGUIDA / OCUPADA / NO_QUEDAN`, como S15.
- `entrarBoulder()` (privado) → `boolean`, como S03.
- `obtenerActividad()` decide sin tener permisos, como S15, y añade el tramo de S16
  (calentar y volver a mirar el cierre).
- `devolverCuerda()` es el bucle de S16.

Tu solución puede ser distinta y correcta si pasa la batería **y** puedes justificar:

1. Qué permisos tienes en cada línea.
2. Por qué ninguna pausa ocurre con permisos.
3. Qué recorrido devuelve cada permiso, y una sola vez.
4. Por qué «ocupado» no usa la alternativa.
5. Qué pasa con la cuerda si se cierra durante el calentamiento.

Si alguna respuesta te cuesta, esa es la sesión que repasar.
