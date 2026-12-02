// MUTANTE S13/original-coger: versión original de cogerConReintento (retiene el permiso al reintentar)
package estudio.s13;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Despensa de una cocina con el protocolo de N permisos (leer 1, modificar N). */
public class Despensa {
    static final long PAUSA_MS = 30;
    final Semaphore semaforo;
    final int permisos;
    int cantidad;

    public Despensa(int cantidad, Semaphore semaforo, int permisos) {
        this.cantidad = cantidad;
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    /** REPARAR 1: coge un ingrediente reintentando mientras esté ocupado. */
    public ResultadoCoger cogerConReintento() {
        ResultadoCoger resultado = null;
        semaforo.acquireUninterruptibly();
        while (resultado == null) {
            if (cantidad == 0) {
                resultado = ResultadoCoger.AGOTADO;
            } else if (semaforo.tryAcquire(permisos - 1)) {
                cantidad--;
                resultado = ResultadoCoger.COGIDO;
                semaforo.release(permisos - 1);
            } else {
                Pausa.dormir(PAUSA_MS);
            }
        }
        semaforo.release();
        return resultado;
    }

    /** REPARAR 2: suma 'cuanto' a la cantidad. */
    public void reponer(int cuanto) {
        semaforo.acquireUninterruptibly(permisos); // sin permisos previos: puede esperar los N
        cantidad = cantidad + cuanto;               // leer y escribir dentro de la misma exclusión
        semaforo.release(permisos);
    }

    /** REPARAR 3: tira una unidad caducada si hay alguna. */
    public boolean tirarCaducado() {
        boolean tirado = false;
        semaforo.acquireUninterruptibly();
        if (cantidad > 0) {
            if (semaforo.tryAcquire(permisos - 1)) {
                cantidad--;
                tirado = true;
                semaforo.release(permisos - 1);
            }
        }
        semaforo.release();
        return tirado;
    }
}
