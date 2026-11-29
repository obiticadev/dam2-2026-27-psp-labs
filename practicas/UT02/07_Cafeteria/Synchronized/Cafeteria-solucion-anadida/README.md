# Cafetería — Solución añadida V1

**Elaboración añadida**, no solución del aula. JDK 17+.
[Enunciado íntegro y V2](../../Enunciado.md)

## Entrada y supuestos

Dos camareras, bandeja de capacidad 50 y caja compartidas en un mismo monitor.
`B` aleatorio 5–50 y `N` aleatorio 10–70. El primer argumento es una semilla
opcional (por defecto 27). Los tipos se alternan para comprobar la recaudación:
jamón 150, bacon 100 y salchichas 80 céntimos. Pausas de 5 ms, dentro de 5–10 ms.

## Solución y etapas

[`Cafeteria.java`](Cafeteria.java):

1. Ambas camareras producen conjuntamente B bocadillos antes de abrir.
2. Un `CountDownLatch(2)` delimita esa apertura; no protege la bandeja.
3. Los clientes arrancan detrás de una puerta común y compran uno cada uno.
4. Si N supera B, las camareras producen hasta N; si no, conservan los sobrantes.
5. Coger, pagar y marcharse son etapas diferentes. La caja se actualiza bajo
   el monitor; no se confunde bandeja vacía con todos los clientes pagados.
6. Las camareras esperan a que salgan todos; main imprime una sola caja tras
   recoger la finalización. Se elige main como presentación final de caja para
   evitar que cada camarera la imprima por duplicado.

## Ejecutar y resultado

```bash
javac -encoding UTF-8 --release 17 Cafeteria.java
java Cafeteria 27
```

Vendidos = N; preparados = `max(B,N)`; sobrantes = `max(0,B-N)`; recaudación =
suma de precios de los N bocadillos retirados. La ocupación nunca supera 50.
El código comprueba estos invariantes, no un orden concreto entre clientes.

## Errores y variante

Cerrar cuando la bandeja quede vacía puede anticiparse a los pagos.
No fabricar hasta N si B > N: los bocadillos iniciales sobrantes son legítimos.
Variar la semilla permite recorrer los casos B < N y B > N.
La V2 con administrador e interrupciones **no está implementada**; conserva su
enunciado separado y no se atribuye esta V1 como solución de ambas versiones.
