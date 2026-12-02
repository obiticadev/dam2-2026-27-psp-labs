package estudio.s22;

import java.util.ArrayDeque;

/**
 * Cinta transportadora sin límite de piezas. Termina de forma natural cuando está vacía
 * y no quedan productores, o de inmediato si se pulsa la parada de emergencia.
 */
public class Cinta {
    /** Marca especial: «no habrá más piezas para ti». Se compara con ==. */
    public static final Pieza FIN = new Pieza(-1);
    final ArrayDeque<Pieza> piezas = new ArrayDeque<>();
    int productoresVivos;
    boolean parada = false;

    public Cinta(int productores) {
        this.productoresVivos = productores;
    }

    /** Ya escrito. */
    public synchronized void meter(Pieza p) {
        piezas.addLast(p);
        notifyAll();
    }

    /**
     * Saca la siguiente pieza, esperando dormido si hace falta.
     *
     * @return una pieza, o FIN según README.md
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    public synchronized Pieza sacar() throws InterruptedException {
        // TODO S22: contrato en README.md.
        throw new UnsupportedOperationException("S22 sacar pendiente");
    }

    /** Un productor avisa de que ya no meterá más piezas. */
    public synchronized void productorTermina() {
        // TODO S22: contrato en README.md.
        throw new UnsupportedOperationException("S22 productorTermina pendiente");
    }

    /** Parada de emergencia: todos los consumidores reciben FIN, queden piezas o no. */
    public synchronized void pararEmergencia() {
        // TODO S22: contrato en README.md.
        throw new UnsupportedOperationException("S22 pararEmergencia pendiente");
    }
}
