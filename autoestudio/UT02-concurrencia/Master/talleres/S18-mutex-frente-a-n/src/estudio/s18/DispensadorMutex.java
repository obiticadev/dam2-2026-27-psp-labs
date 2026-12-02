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
        // TODO S18: contrato en README.md.
        throw new UnsupportedOperationException("S18 meter pendiente");
    }

    /** @return HECHO o VACIO. Nunca OCUPADO. */
    public ResultadoOperacion sacar() {
        // TODO S18: contrato en README.md.
        throw new UnsupportedOperationException("S18 sacar pendiente");
    }
}
