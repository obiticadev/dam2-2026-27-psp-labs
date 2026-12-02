package estudio.s14;

import java.util.concurrent.Semaphore;

/** Ya escrito. La alternativa: un puesto de patinetes con su propio mutex. */
public class Patinetes {
    final Semaphore mutex; // 1 permiso
    int disponibles;

    public Patinetes(int disponibles, Semaphore mutex) {
        this.disponibles = disponibles;
        this.mutex = mutex;
    }

    /** @return true si se ha prestado un patinete; false si no quedaba ninguno */
    public boolean prestar() {
        boolean prestado = false;
        mutex.acquireUninterruptibly();
        if (disponibles > 0) {
            disponibles--;
            prestado = true;
        }
        mutex.release();
        return prestado;
    }
}
