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
        // TODO S29: mismo contrato; aquí OCUPADO es interno: se reintenta con pausa.
        throw new UnsupportedOperationException("S29 ocupar (semáforo) pendiente");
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
