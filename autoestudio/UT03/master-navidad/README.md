# Máster de Navidad PSP

Web para aprender en siete días los nueve ejercicios de sockets TCP de la UT03. Cada lección es una animación por pasos con pistas; no incluye soluciones. Lo que se ve es una simulación: los puertos y el orden cambian en Java real.

## Uso diario

1. **Mira** la animación.
2. **Dibuja** en papel las cajas, los puertos y las tablas de turnos, con las pistas cerradas.
3. **Programa** el ejercicio desde cero.
4. **Comprueba** con la lista de casos y marca los que pasen. La lección queda hecha al marcarlos todos.

El progreso se guarda solo en ese navegador.

Teclas: `←` `→` cambian de paso, `R` repite, `Espacio` pausa, `+` `−` o Ctrl + rueda amplían y `0` vuelve al encuadre.

## Órdenes

Hace falta Node 22.23.4 o posterior. La primera vez, `npm ci`.

| Orden | Para qué |
|---|---|
| `npm run dev` | Abrir la web en `http://localhost:4321` (se detiene con `npx astro dev stop`) |
| `npm run build` | Compilar en `dist/`. Falla si una lección tiene errores |
| `npm test` | Probar el contenido y los cálculos del motor |
| `npm run check` | Revisar los tipos |
| `npm run test:navegador` | Recorrer todos los pasos con Chromium. Necesita `npm run build` antes. Si Chromium no está en `/usr/bin/chromium`, indica su ruta en `CHROMIUM` |

## Relación con la chuleta

[`../chuleta-psp.html`](../chuleta-psp.html) es la única fuente de los enunciados, las comprobaciones y los avisos: se leen al compilar. Para corregirlos, edita la chuleta. Cada compilación publica también una copia en `/chuleta.html`, que Git ignora.

Si cambias el texto de una comprobación, volverá a aparecer sin marcar.

## Editar una lección

Las lecciones están en `src/ejercicios/`, una por archivo. Cada paso declara la escena **completa** y el motor anima la diferencia con el paso anterior. Los campos están explicados en `src/ejercicios/tipos.ts`.

- Una pieza conserva su `id` entre pasos si es la misma; con otro `id`, sale una y entra otra.
- `en: [x, y]` son celdas del suelo: `x` baja hacia la derecha e `y` hacia la izquierda.
- La cámara se calcula sola.
- `pista.plantilla` es el `id` de un título de la chuleta.

El diseño y sus motivos están en [`DISEÑO.md`](DISEÑO.md).

## Publicación en Cloudflare Pages

Se conecta el repositorio desde el panel de Cloudflare, sin `wrangler`:

| Ajuste | Valor |
|---|---|
| Directorio raíz | `autoestudio/UT03/master-navidad` |
| Orden de compilación | `npm run build` |
| Directorio de salida | `dist` |
| Rutas vigiladas | `autoestudio/UT03/*`, para incluir la chuleta |

La versión de Node sale de `.node-version`.
