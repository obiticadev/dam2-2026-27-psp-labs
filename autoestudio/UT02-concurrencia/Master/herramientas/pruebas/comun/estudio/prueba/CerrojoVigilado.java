package estudio.prueba;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

/** ReentrantLock de pruebas: mismo comportamiento, con contadores y gancho opcional. */
public class CerrojoVigilado extends ReentrantLock {
    public final String nombre;
    public final AtomicInteger cierres = new AtomicInteger();
    public final AtomicInteger aperturas = new AtomicInteger();
    public final AtomicInteger intentosFallidos = new AtomicInteger();
    /** Se ejecuta en el hilo que opera tras lock/tryLock correcto ("lock") o tras unlock ("unlock"). */
    public volatile Consumer<String> gancho;

    public CerrojoVigilado(String nombre) {
        this.nombre = nombre;
    }

    private void avisar(String operacion) {
        Consumer<String> g = gancho;
        if (g != null) {
            g.accept(operacion);
        }
    }

    @Override
    public void lock() {
        super.lock();
        cierres.incrementAndGet();
        avisar("lock");
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {
        super.lockInterruptibly();
        cierres.incrementAndGet();
        avisar("lock");
    }

    @Override
    public boolean tryLock() {
        boolean conseguido = super.tryLock();
        if (conseguido) {
            cierres.incrementAndGet();
            avisar("lock");
        } else {
            intentosFallidos.incrementAndGet();
            avisar("tryLock-falla");
        }
        return conseguido;
    }

    @Override
    public boolean tryLock(long tiempo, TimeUnit unidad) throws InterruptedException {
        boolean conseguido = super.tryLock(tiempo, unidad);
        if (conseguido) {
            cierres.incrementAndGet();
            avisar("lock");
        } else {
            intentosFallidos.incrementAndGet();
            avisar("tryLock-falla");
        }
        return conseguido;
    }

    @Override
    public void unlock() {
        super.unlock();
        aperturas.incrementAndGet();
        avisar("unlock");
    }

    @Override
    public String toString() {
        return "cerrojo «" + nombre + "»";
    }
}
