package estudio.s28;

import java.util.concurrent.Semaphore;

/** Ya escrito (equivale a Tiempo de 30Nov, sin la puntuación). */
public class Reloj {
    final Semaphore semaforo;
    final int permisos;
    boolean terminado = false;

    public Reloj(Semaphore semaforo, int permisos) {
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    public boolean haTerminado() {
        boolean valor;
        semaforo.acquireUninterruptibly();
        valor = terminado;
        semaforo.release();
        return valor;
    }

    public void terminar() {
        semaforo.acquireUninterruptibly(permisos);
        terminado = true;
        semaforo.release(permisos);
    }
}
