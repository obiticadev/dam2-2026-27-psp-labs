package estudio.s18;

import java.util.concurrent.Semaphore;

/** El dispensador de S11 con un mutex: lectores y escritores se excluyen todos entre sí. */
public class DispensadorMutex {
    final Semaphore mutex; // 1 permiso
    final int capacidad;
    int unidades;

    public DispensadorMutex(int capacidad, int unidades, Semaphore mutex) {
        this.capacidad = capacidad;
        this.unidades = unidades;
        this.mutex = mutex;
    }

    /** Ya escrito. */
    public int leerUnidades() {
        int valor;
        mutex.acquireUninterruptibly();
        valor = unidades;
        mutex.release();
        return valor;
    }

    /** @return HECHO o LLENO. Nunca OCUPADO: si el mutex está cogido, espera. */
    public ResultadoOperacion meter() {
        ResultadoOperacion resultado;
        mutex.acquireUninterruptibly();
        if (unidades < capacidad) {
            unidades++;
            resultado = ResultadoOperacion.HECHO;
        } else {
            resultado = ResultadoOperacion.LLENO;
        }
        mutex.release();
        return resultado;
    }

    /** @return HECHO o VACIO. Nunca OCUPADO. */
    public ResultadoOperacion sacar() {
        ResultadoOperacion resultado;
        mutex.acquireUninterruptibly();
        if (unidades > 0) {
            unidades--;
            resultado = ResultadoOperacion.HECHO;
        } else {
            resultado = ResultadoOperacion.VACIO;
        }
        mutex.release();
        return resultado;
    }
}
