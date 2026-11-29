# Chuleta UT02 — `Lock` · `Semaphore` · `synchronized`

| El enunciado dice… | Usa | Ir a |
|---|---|---|
| Varios hilos meten/sacan de una colección; si no pueden, **reintentan** | `ReentrantLock` | [1. Lock](#1-lock) |
| Muchos **leen** un estado (día/noche, granjero dormido) y **uno lo cambia** | `Semaphore(N)` | [2. Semáforo](#2-semaforo) |
| El hilo debe **esperar dormido** a que haya hueco o dato | `synchronized` + `wait()` | [3. synchronized](#3-synchronized) |
| «Solo semáforos», «solo locks»… | El que pidan | El profesor resuelve el mismo ejercicio con varios |

**Reglas del profesor:** un cierre por recurso compartido · `start()`, nunca `run()` ·
sin `volatile` ni `interrupt()` ·
sin `while (true)`, `break` ni `continue`: el bucle sale por su condición · `join()` solo si lo dominas · `Executor` no entra.

Plantillas que compilan y terminan solas: `plantillas/PlantillaLock.java`,
`PlantillaSemaforo.java`, `PlantillaSynchronized.java`.

---

## 1. Lock

**Cuándo:** exclusión simple sobre un recurso. El método **no espera**: devuelve
`false`/`null` y el actor reintenta tras un `sleep`.

### Declarar

```java
import java.util.concurrent.locks.ReentrantLock;

private final ReentrantLock lock = new ReentrantLock();
```

### Uso básico (siempre con `finally`)

```java
lock.lock();
try {
    // leer y modificar el recurso
} finally {
    lock.unlock();
}
```

### Patrón A — meter / sacar con reintento

```java
boolean meter(Helado h) {
    lock.lock();
    try {
        if (nevera.size() >= MAX) {
            return false;            // lleno → reintentar fuera
        }
        nevera.push(h);
        return true;
    } finally {
        lock.unlock();
    }
}
```

```java
Helado sacar() {
    lock.lock();
    try {
        if (nevera.isEmpty()) {
            return null;             // vacío → reintentar fuera
        }
        return nevera.pop();
    } finally {
        lock.unlock();
    }
}
```

El actor reintenta **sin** tener el lock:

```java
while (!nevera.meter(h)) {
    Thread.sleep(100);
}
```

### Patrón B — bucle del actor con bandera de fin

```java
granjero.lock.lock();
while (granjero.esDormido) {
    granjero.lock.unlock();          // soltar para trabajar
    huevera.meterHuevo(new Huevo());
    Thread.sleep(1000);
    granjero.lock.lock();            // coger antes de comprobar
}
granjero.lock.unlock();
```

### Patrón C — escribir la bandera (quien termina)

```java
Thread.sleep(7000);
lock.lock();
try {
    esDormido = false;
} finally {
    lock.unlock();
}
```

### Patrón D — fin por productores (vacío **y** sin productores)

**Problema:** el niño no sabe cuándo parar. Si la nevera está vacía, ¿espera o se va?
Solo se va si **está vacía y ya no queda ningún heladero**.

`sacar()` puede devolver tres cosas:

| Devuelve | Significa | El niño… |
|---|---|---|
| un helado | había helado | se lo come |
| `null` | vacía, pero quedan heladeros | espera y reintenta |
| `FIN` | vacía y sin heladeros | sale del bucle |

**1. En la `Nevera`:** el contador y la marca de fin

```java
// helado especial que significa "se acabó"
static final Helado FIN = new Helado();

// cuántos heladeros siguen trabajando
private int heladerosVivos;

Nevera(int heladeros) {
    heladerosVivos = heladeros;   // lo pasa el main: 5
}
```

**2. En la `Nevera`:** el heladero avisa al terminar

```java
void heladeroTermina() {
    lock.lock();
    try {
        heladerosVivos--;
    } finally {
        lock.unlock();
    }
}
```

**3. En la `Nevera`:** sacar decide con el lock cogido

```java
Helado sacar() {
    lock.lock();
    try {
        if (!nevera.isEmpty()) {
            return nevera.pop();      // hay helado
        }
        if (heladerosVivos == 0) {
            return FIN;               // vacía y sin heladeros
        }
        return null;                  // vacía, pero vendrán más
    } finally {
        lock.unlock();
    }
}
```

**4. Heladero:** hace sus helados y avisa

```java
public void run() {
    for (int i = 0; i < 10; i++) {
        while (!nevera.meter(new Helado())) {
            Thread.sleep(100);
        }
    }
    nevera.heladeroTermina();         // ¡al final, fuera del for!
}
```

**5. Niño:** come hasta recibir `FIN`

```java
public void run() {
    boolean fin = false;
    while (!fin) {
        Helado h = nevera.sacar();
        if (h == FIN) {
            fin = true;               // el while ya no repite: salida natural
        } else if (h == null) {
            Thread.sleep(100);        // vacía: reintentar
        } else {
            System.out.println("Como " + h);
        }
    }
}
```

**Main:** `new Nevera(5)` y arrancar 5 heladeros, porque el número tiene que coincidir.

### Dos locks a la vez

```java
lockHuevera.lock();
granjero.lock.lock();               // SIEMPRE en el mismo orden
// ...
granjero.lock.unlock();
lockHuevera.unlock();
```

> ❌ `unlock()` sin `finally` · ❌ `sleep()` con el lock cogido ·
> ❌ usar el resultado de `sacar()` sin mirar `null`

---

## 2. Semáforo

**Cuándo:** muchos hilos **leen** un estado a la vez y uno lo **escribe**.
También vale `Semaphore(1)` como si fuera un `Lock`.

### Cuántos permisos

**N = nº de hilos que usan ese recurso.** Leer = 1 permiso. Escribir = los N
(1 al leer + `tryAcquire(N - 1)` si hay que modificar, ver patrón C).

| Ejercicio | Semáforo | N |
|---|---|---|
| Gallinas | `semaforoGranjero`, `semaforoHuevera` | **20** (10 + 5 + 2 + 3 hilos) |
| Herrería | `semaforoDia`, `semaforoGuardia` | **4** (2 herreros + 2 ladrones) |
| Herrería | `semaforoCofre` | **3** (2 herreros + ladrón diurno) |

### Declarar

```java
import java.util.concurrent.Semaphore;

static final int N = 20;
Semaphore semaforo = new Semaphore(N);
```

### Patrón A — leer (1 permiso)

```java
boolean estaDormido() {
    semaforo.acquireUninterruptibly();
    try {
        return dormido;
    } finally {
        semaforo.release();
    }
}
```

### Patrón B — escribir (los N de una vez)

```java
Thread.sleep(7000);
semaforo.acquireUninterruptibly(N);  // nadie más dentro
try {
    dormido = false;
} finally {
    semaforo.release(N);
}
```

### Patrón C — meter / sacar: leer con 1, ampliar a N solo si hace falta

Mirar si hay hueco es **leer** → 1 permiso, y varios hilos lo hacen a la vez.
Solo si hay hueco se piden los **N−1 que faltan, sin soltar el primero**.
Mientras se tiene ese 1 permiso nadie puede modificar, así que lo comprobado sigue valiendo.

```java
boolean meter(Huevo h) {
    boolean metido = false;
    semaforo.acquireUninterruptibly();         // 1: leer
    if (huevera.size() < MAX) {                // ¿hay hueco?
        if (semaforo.tryAcquire(N - 1)) {      // sí: pedir el resto
            huevera.push(h);                   // ya tengo los N
            metido = true;
            semaforo.release(N - 1);           // devuelvo el resto
        }
    }
    semaforo.release();                        // devuelvo el primero
    return metido;                             // false → reintentar
}
```

```java
Huevo sacar() {
    Huevo h = null;
    semaforo.acquireUninterruptibly();         // 1: leer
    if (!huevera.isEmpty()) {                  // ¿hay huevo?
        if (semaforo.tryAcquire(N - 1)) {
            h = huevera.pop();
            semaforo.release(N - 1);
        }
    }
    semaforo.release();
    return h;                                  // null → reintentar
}
```

**Por qué `tryAcquire` y no `acquire(N - 1)`:** si dos hilos tienen 1 permiso cada uno
y los dos esperan los N−1 restantes, ninguno los consigue nunca (**interbloqueo**).
`tryAcquire` no espera: si no puede, devuelve `false`, el hilo suelta su permiso y reintenta.

**Orden:** primero la condición y después `tryAcquire`, cada uno en su `if`.
Se devuelve **exactamente** lo que se cogió: `N−1` dentro del `if` y 1 al final.

### Patrón D — bucle del actor

```java
while (granjero.estaDormido()) {      // dentro coge y suelta 1 permiso (patrón A)
    Huevo h = new Huevo();
    if (huevera.meter(h)) {
        System.out.println("Pongo " + h);
    } else {
        System.out.println("Huevera llena u ocupada");
    }
    Thread.sleep(1000);               // ritmo de la gallina, sin permisos
}
```

Con dos banderas (Herrería), coger un permiso de cada una **en el mismo orden**:

```java
Ciclo.semaforoDia.acquire();
Guardia.semaforoGuardia.acquire();
boolean seguir = Ciclo.esDia && Guardia.esDormido;
Guardia.semaforoGuardia.release();
Ciclo.semaforoDia.release();
```

### Patrón E — contar huecos · ⚪ FUERA DE EXAMEN

*No lo usa el profesor. Solo como referencia.*

```java
Semaphore huecos = new Semaphore(MAX);
Semaphore items  = new Semaphore(0);
Semaphore mutex  = new Semaphore(1);  // la lista necesita su exclusión

// productor
huecos.acquire();
mutex.acquire();
caja.push(b);
mutex.release();
items.release();

// consumidor
items.acquire();
mutex.acquire();
b = caja.pop();
mutex.release();
huecos.release();
```

> ❌ `if (tryAcquire(N-1) && hayHueco)` (lo hace el profesor): si `tryAcquire` acierta
> pero no hay hueco, esos N−1 **no se devuelven nunca** · ❌ `acquire(N-1)` con 1 ya cogido
> → interbloqueo · ❌ `release()` distinto de lo adquirido · ❌ modificar sin el semáforo

`acquireUninterruptibly()` evita el `try/catch (InterruptedException)`.
Con `acquire()` hay que ponerlo.

---

## 3. synchronized

**Cuándo:** el hilo debe **esperar dormido** (sin reintentar) a que cambie algo.

### Formas

```java
synchronized void metodo() {        // monitor = this
    // ...
}

synchronized (objeto) {             // bloque sobre un objeto
    // ...
}

synchronized (Clase.class) {        // para variables static
    Clase.valor++;
}
```

### Patrón A — productor / consumidor con `wait()` / `notifyAll()`

```java
synchronized void meter(Helado h) throws InterruptedException {
    while (nevera.size() >= MAX) {
        wait();                      // suelta el monitor y duerme
    }
    nevera.push(h);
    notifyAll();                     // despierta a los que esperan dato
}
```

```java
synchronized Helado sacar() throws InterruptedException {
    while (nevera.isEmpty()) {
        wait();
    }
    Helado h = nevera.pop();
    notifyAll();                     // despierta a los que esperan hueco
    return h;
}
```

### Patrón B — fin natural (el del profesor no acaba nunca)

Misma idea que el [patrón D de Lock](#patron-d-fin-por-productores-vacio-y-sin-productores): contador de productores vivos + marca `FIN`.
Aquí el consumidor **duerme** en vez de reintentar.

```java
synchronized Integer sacar() throws InterruptedException {
    while (pila.isEmpty() && productoresVivos > 0) {
        wait();
    }
    if (pila.isEmpty()) {
        return FIN;                  // vacío y sin productores
    }
    Integer dato = pila.pop();
    notifyAll();
    return dato;
}
```

```java
synchronized void productorTermina() {
    productoresVivos--;
    notifyAll();                     // ¡si no, se quedan dormidos!
}
```

### Patrón C — `static` compartido entre clases

```java
// en ClaseA
synchronized (ClaseA.class) {
    ClaseA.valor++;
}

// en ClaseB: el MISMO monitor
synchronized (ClaseA.class) {
    ClaseA.valor--;
}
```

> ❌ `if` + `wait()` → siempre `while` (fallo de `Almacen`) ·
> ❌ `wait()`/`notifyAll()` fuera de `synchronized` del mismo objeto ·
> ❌ `synchronized` de instancia para proteger un `static` · ❌ `notify()` → mejor `notifyAll()`

---

## 4. Común a los tres

### Main

```java
public static void main(String[] args) {
    Granjero granjero = new Granjero();
    Huevera huevera = new Huevera();

    for (int i = 0; i < 10; i++) {
        Gallina g = new Gallina(i, granjero, huevera);
        new Thread(g).start();       // nunca g.run()
    }
    for (int i = 0; i < 2; i++) {
        Buitre b = new Buitre(i, granjero, huevera);
        new Thread(b).start();
    }
    new Thread(granjero).start();
}
```

### Actor

```java
class Gallina implements Runnable {
    private final Granjero granjero;
    private final Huevera huevera;

    Gallina(int id, Granjero granjero, Huevera huevera) {
        this.granjero = granjero;
        this.huevera = huevera;
    }

    @Override
    public void run() {
        // bucle mientras no haya fin
    }
}
```

Recurso compartido **por constructor** (recomendado) o con `static`
(cuidado: un `synchronized` de instancia no protege un `static`).

### Cómo termina

| Fin | Cómo |
|---|---|
| Por tiempo (granjero 7 s, guardia 30 s) | Un hilo hace `sleep(T)` y cambia la bandera en exclusiva |
| Por productores (N helados) | `productoresVivos--` al acabar; consumidor sale si vacío **y** 0 |
| Por consumidor (buitre > 200 g) | Contador local en el `while` del actor |
| Por fases (día/noche) | Hilo `Ciclo` con un `for` que alterna la bandera |

### Ejercicios del laboratorio

| N.º | Ejercicio | Recurso (MAX) | Fin | Mecanismo |
|---|---|---|---|---|
| 02 | Heladería | Nevera (25) | Sin heladeros y nevera vacía | `Lock` y `synchronized` |
| 03 | Gallinas | Huevera (12) | Granjero a los 7 s | `Lock` y semáforos de 20 |
| 04 | Tuercas | Caja (25) | Caja llena → contable | Capacidad + exclusión |
| 05 | ZampaBombones | Bombonera (12) | Chefs acabados y vacía | `synchronized` + espera |
| 06 | Sopa de letras | 2 letras | Buscador encuentra `az` | Monitor + bandera |
| 07 | Cafetería | Bandeja (50) + caja | Todos pagan | Un cierre para los dos |
| 09 | Herrería | Cofre (20) | 3 días; guardia a los 30 s | Semáforos de 3, 4 y 4 |
| 11 | Pizzería | Refrigerador (500) | Repartidor a los 30 s | Dos recursos |
