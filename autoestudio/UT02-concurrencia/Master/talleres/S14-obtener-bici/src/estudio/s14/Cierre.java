package estudio.s14;

import java.util.concurrent.Semaphore;

/** Ya escrito. Bandera de cierre con el protocolo de N permisos (patrones A y B). */
public class Cierre {
    final Semaphore semaforo;
    final int permisos;
    boolean cerrado = false;

    public Cierre(Semaphore semaforo, int permisos) {
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    public boolean estaCerrado() {
        boolean valor;
        semaforo.acquireUninterruptibly();
        valor = cerrado;
        semaforo.release();
        return valor;
    }

    public void cerrar() {
        semaforo.acquireUninterruptibly(permisos);
        cerrado = true;
        semaforo.release(permisos);
    }
}
