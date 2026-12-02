// MUTANTE S22/if-en-vez-de-while: espera con if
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
        Pieza resultado;
        if (piezas.isEmpty() && productoresVivos > 0 && !parada) {
            wait();
        }
        if (parada || piezas.isEmpty()) {
            resultado = FIN;
        } else {
            resultado = piezas.pollFirst();
        }
        return resultado;
    }

    /** Un productor avisa de que ya no meterá más piezas. */
    public synchronized void productorTermina() {
        productoresVivos--;
        notifyAll(); // ¡si no, los consumidores se quedan dormidos!
    }

    /** Parada de emergencia: todos los consumidores reciben FIN, queden piezas o no. */
    public synchronized void pararEmergencia() {
        parada = true;
        notifyAll();
    }
}
