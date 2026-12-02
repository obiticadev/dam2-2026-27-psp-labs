# Pistas S09

<details><summary>Pista 1 · pregunta guía</summary>

¿Qué método de `Semaphore` devuelve un `boolean` en vez de esperar? En el bucle, ¿qué
dos condiciones hacen que se deje de intentar?
</details>

<details><summary>Pista 2 · decisiones</summary>

- `intentarEntrar`: traduce el `boolean` del intento al enum.
- Bucle: `while (!probado && intentos < maxIntentos)`. Dentro: contar el intento;
  si `DENTRO` → pausa de prueba, salir, marcar probado. Si no, y no era el último →
  pausa de reintento.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
} else if (intentos < maxIntentos) {
    Pausa.dormir(ESPERA_REINTENTO_MS);
}
```
</details>
