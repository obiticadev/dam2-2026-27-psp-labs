package estudio.prueba;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

/**
 * Semáforo de pruebas. Se comporta exactamente como Semaphore (hereda de él) y
 * además anota qué permisos retiene cada hilo. No coordina a los hilos del alumno:
 * solo observa. El gancho opcional permite que una prueba detenga un hilo en un
 * punto concreto para provocar una intercalación determinada.
 */
public class SemaforoVigilado extends Semaphore {
    public final String nombre;
    public final int inicial;
    private final Map<Thread, Integer> retenidos = new ConcurrentHashMap<>();
    private final Map<Thread, Integer> fallosSinSoltar = new ConcurrentHashMap<>();
    public final AtomicInteger adquiridos = new AtomicInteger();
    public final AtomicInteger liberados = new AtomicInteger();
    /** Veces que un hilo pide un permiso suelto teniendo ya alguno de este semáforo. */
    public final AtomicInteger adquisicionesConPermiso = new AtomicInteger();
    /** Veces que un hilo falla dos tryAcquire seguidos sin soltar lo que tiene. */
    public final AtomicInteger reintentosReteniendo = new AtomicInteger();
    /** Veces que un hilo libera más de lo que tiene adquirido de este semáforo. */
    public final AtomicInteger liberacionesSinAdquirir = new AtomicInteger();
    public final AtomicInteger intentosFallidos = new AtomicInteger();
    /** En semáforos de capacidad, otro hilo puede devolver el permiso: no se cuenta como error. */
    public volatile boolean liberacionAjenaPermitida = false;
    /** Se ejecuta en el hilo que opera, después de cada operación: (operación, permisos). */
    public volatile BiConsumer<String, Integer> gancho;

    public SemaforoVigilado(String nombre, int permisos) {
        super(permisos);
        this.nombre = nombre;
        this.inicial = permisos;
    }

    public int retenidosPor(Thread hilo) {
        return retenidos.getOrDefault(hilo, 0);
    }

    public int retenidosPorActual() {
        return retenidosPor(Thread.currentThread());
    }

    private void antesDeEsperar(int permisos) {
        if (permisos == 1 && retenidosPorActual() > 0) {
            adquisicionesConPermiso.incrementAndGet();
        }
    }

    private void anotarAdquisicion(int permisos, String operacion) {
        retenidos.merge(Thread.currentThread(), permisos, Integer::sum);
        adquiridos.addAndGet(permisos);
        avisar(operacion, permisos);
    }

    private void anotarFallo(int permisos) {
        intentosFallidos.incrementAndGet();
        if (retenidosPorActual() > 0) {
            int seguidos = fallosSinSoltar.merge(Thread.currentThread(), 1, Integer::sum);
            if (seguidos >= 2) {
                reintentosReteniendo.incrementAndGet();
            }
        }
        avisar("tryAcquire-falla", permisos);
    }

    private void avisar(String operacion, int permisos) {
        BiConsumer<String, Integer> g = gancho;
        if (g != null) {
            g.accept(operacion, permisos);
        }
    }

    @Override
    public void acquire() throws InterruptedException {
        antesDeEsperar(1);
        super.acquire();
        anotarAdquisicion(1, "acquire");
    }

    @Override
    public void acquire(int permisos) throws InterruptedException {
        antesDeEsperar(permisos);
        super.acquire(permisos);
        anotarAdquisicion(permisos, "acquire");
    }

    @Override
    public void acquireUninterruptibly() {
        antesDeEsperar(1);
        super.acquireUninterruptibly();
        anotarAdquisicion(1, "acquire");
    }

    @Override
    public void acquireUninterruptibly(int permisos) {
        antesDeEsperar(permisos);
        super.acquireUninterruptibly(permisos);
        anotarAdquisicion(permisos, "acquire");
    }

    @Override
    public boolean tryAcquire() {
        return tryAcquire(1);
    }

    @Override
    public boolean tryAcquire(int permisos) {
        boolean conseguido = super.tryAcquire(permisos);
        if (conseguido) {
            anotarAdquisicion(permisos, "tryAcquire-ok");
        } else {
            anotarFallo(permisos);
        }
        return conseguido;
    }

    @Override
    public boolean tryAcquire(long tiempo, TimeUnit unidad) throws InterruptedException {
        return tryAcquire(1, tiempo, unidad);
    }

    @Override
    public boolean tryAcquire(int permisos, long tiempo, TimeUnit unidad) throws InterruptedException {
        boolean conseguido = super.tryAcquire(permisos, tiempo, unidad);
        if (conseguido) {
            anotarAdquisicion(permisos, "tryAcquire-ok");
        } else {
            anotarFallo(permisos);
        }
        return conseguido;
    }

    @Override
    public void release() {
        release(1);
    }

    @Override
    public void release(int permisos) {
        Thread actual = Thread.currentThread();
        int tiene = retenidosPor(actual);
        if (permisos > tiene && !liberacionAjenaPermitida) {
            liberacionesSinAdquirir.incrementAndGet();
        }
        int quedan = Math.max(0, tiene - permisos);
        if (quedan == 0) {
            retenidos.remove(actual);
        } else {
            retenidos.put(actual, quedan);
        }
        fallosSinSoltar.remove(actual);
        liberados.addAndGet(permisos);
        super.release(permisos);
        avisar("release", permisos);
    }

    @Override
    public String toString() {
        return "semáforo «" + nombre + "» (" + availablePermits() + " de " + inicial + " disponibles)";
    }
}
