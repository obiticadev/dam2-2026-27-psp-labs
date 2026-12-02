// MUTANTE S29/semaforo-ocupado-como-lleno: devuelve LLENO cuando solo estaba ocupado
package estudio.s29;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Protocolo de N permisos. 'libres' y 'cerrado' comparten el mismo semáforo. */
public class VestuarioSemaforo implements Vestuario {
    static final long PAUSA_MS = 20;
    final Semaphore semaforo;
    final int permisos;
    int libres;
    boolean cerrado = false;

    public VestuarioSemaforo(int libres, Semaphore semaforo, int permisos) {
        this.libres = libres;
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    @Override
    public ResultadoTaquilla ocupar() {
        ResultadoTaquilla resultado = null;
        while (resultado == null) {
            semaforo.acquireUninterruptibly();
            if (cerrado) {
                resultado = ResultadoTaquilla.CERRADO;
                semaforo.release();
            } else if (libres == 0) {
                resultado = ResultadoTaquilla.LLENO;
                semaforo.release();
            } else if (semaforo.tryAcquire(permisos - 1)) {
                libres--;
                resultado = ResultadoTaquilla.ASIGNADA;
                semaforo.release(permisos);
            } else {
                resultado = ResultadoTaquilla.LLENO;
                semaforo.release();
            }
        }
        return resultado;
    }

    /** Ya escrito: escritura con los N (puede esperar: empieza sin permisos). */
    @Override
    public void liberar() {
        semaforo.acquireUninterruptibly(permisos);
        libres++;
        semaforo.release(permisos);
    }

    @Override
    public void cerrar() {
        semaforo.acquireUninterruptibly(permisos);
        cerrado = true;
        semaforo.release(permisos);
    }

    @Override
    public int libres() {
        int valor;
        semaforo.acquireUninterruptibly();
        valor = libres;
        semaforo.release();
        return valor;
    }
}
