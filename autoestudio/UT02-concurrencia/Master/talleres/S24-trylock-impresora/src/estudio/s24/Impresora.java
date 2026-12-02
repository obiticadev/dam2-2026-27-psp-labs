package estudio.s24;

import estudio.comun.Pausa;
import java.util.concurrent.locks.ReentrantLock;

/** Impresora compartida. Nadie espera en la cola: o imprime ya, o vuelve más tarde. */
public class Impresora {
    static final long IMPRESION_MS = 300;
    static final long ESPERA_MS = 100;
    final ReentrantLock cerrojo;
    int paginasImpresas = 0;

    public Impresora(ReentrantLock cerrojo) {
        this.cerrojo = cerrojo;
    }

    /** Un intento sin esperar. @return IMPRESO u OCUPADA */
    public ResultadoImpresion intentarImprimir(int paginas) {
        // TODO S24: contrato en README.md.
        throw new UnsupportedOperationException("S24 intentarImprimir pendiente");
    }

    /** @return true si llegó a imprimir antes de agotar maxIntentos */
    public boolean imprimirConReintento(int paginas, int maxIntentos) {
        // TODO S24: contrato en README.md.
        throw new UnsupportedOperationException("S24 imprimirConReintento pendiente");
    }
}
