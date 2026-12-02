// MUTANTE S10/escribe-con-uno: el escritor solo pide 1 permiso
package estudio.s10;

import java.util.concurrent.Semaphore;

/**
 * Pizarra que consultan muchos hilos (leer = 1 permiso, varios a la vez) y que un
 * reloj cambia de vez en cuando (escribir = los N permisos de una vez).
 */
public class Pizarra {
    final Semaphore semaforo; // N permisos
    final int permisos;
    Fase fase = Fase.MANANA;

    public Pizarra(Semaphore semaforo, int permisos) {
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    /** @return la fase actual; varios hilos pueden leer a la vez */
    public Fase leerFase() {
        Fase valor;
        semaforo.acquireUninterruptibly();
        valor = fase;
        semaforo.release();
        return valor;
    }

    /** Cambia la fase con acceso exclusivo; espera a que no quede ningún lector. */
    public void cambiarFase(Fase nueva) {
        semaforo.acquireUninterruptibly();
        fase = nueva;
        semaforo.release();
    }
}
