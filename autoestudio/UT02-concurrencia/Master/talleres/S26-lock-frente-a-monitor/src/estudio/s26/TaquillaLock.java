package estudio.s26;

import java.util.concurrent.locks.ReentrantLock;

/** La taquilla de S03 con cierre, protegida con ReentrantLock. */
public class TaquillaLock {
    final ReentrantLock cerrojo;
    int entradas;
    boolean cerrada = false;

    public TaquillaLock(int entradas, ReentrantLock cerrojo) {
        this.entradas = entradas;
        this.cerrojo = cerrojo;
    }

    /** Ya escrito. */
    public void cerrar() {
        cerrojo.lock();
        try {
            cerrada = true;
        } finally {
            cerrojo.unlock();
        }
    }

    /** @return CERRADA (prioridad), VENDIDA o AGOTADA */
    public ResultadoVenta vender() {
        // TODO S26: contrato en README.md.
        throw new UnsupportedOperationException("S26 vender (Lock) pendiente");
    }
}
