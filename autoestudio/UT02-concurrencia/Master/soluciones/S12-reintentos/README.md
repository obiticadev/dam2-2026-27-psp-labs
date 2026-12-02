# Solución razonada S12 · Reintentos

```java
public ResultadoRetirada retirarConReintento() {
    ResultadoRetirada resultado = null;
    while (resultado == null) {
        semaforo.acquireUninterruptibly();              // leer con 1
        if (unidades == 0) {
            resultado = ResultadoRetirada.VACIO;
            semaforo.release();
        } else if (semaforo.tryAcquire(permisos - 1)) { // ampliar a N
            unidades--;
            resultado = ResultadoRetirada.RETIRADA;
            semaforo.release(permisos);                 // los N juntos
        } else {
            semaforo.release();                         // soltar ANTES de esperar
            Pausa.dormir(PAUSA_REINTENTO_MS);
        }
    }
    return resultado;
}
```

## Razonamiento

- **Tres estados, dos resultados.** «Ocupado» no es un resultado: es la rama que deja
  `resultado` a `null` y provoca otra vuelta. «Vacío» sí termina.
- **Soltar antes de esperar.** Con el permiso, mientras duermes nadie puede escribir
  y tú tampoco puedes progresar. Si además vuelves a pedir otro permiso de lectura,
  acumulas permisos hasta quedarte bloqueado: el mutante `reintenta-reteniendo`
  acaba con el hilo detenido para siempre.
- **Volver a leer.** Lo que leíste deja de valer en cuanto sueltas el permiso. El mutante
  `lectura-antigua` lee una vez fuera del bucle; si otro escritor vacía el almacén
  durante la pausa, acaba con `unidades = -1`.
- `release(permisos)` en la rama de éxito devuelve los N de una vez. Es lo mismo que
  `release(permisos - 1)` y luego `release()`. Lo que importa es devolver exactamente
  lo adquirido en esa rama.

## Progreso: lo que el contrato no garantiza

Si muchos hilos leen continuamente, un escritor puede encontrarse **siempre** con algún
permiso ocupado. La pausa reduce la competencia, pero no hay turno garantizado. El
estrés de la prueba pasa en la práctica; no demuestra que pase siempre.

## Variante

```java
int vueltas = 0;
while (resultado == null) {
    ... else {
        semaforo.release();
        vueltas++;
        if (vueltas >= maxVueltas) { resultado = AGOTADO_PLAZO; } else { Pausa.dormir(...); }
    }
}
```
