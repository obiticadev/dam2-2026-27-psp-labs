package estudio.s03;

import java.util.concurrent.Semaphore;

/** Taquilla de un concierto con varias vendedoras trabajando a la vez. */
public class Taquilla {
    final Semaphore semaforo; // 1 permiso
    int entradas;

    public Taquilla(int entradas, Semaphore semaforo) {
        this.entradas = entradas;
        this.semaforo = semaforo;
    }

    /** Ya escrito: modelo de lectura trivial con un único return. */
    public int entradasRestantes() {
        int valor;
        semaforo.acquireUninterruptibly();
        valor = entradas;
        semaforo.release();
        return valor;
    }

    /**
     * Intenta vender una entrada.
     *
     * @return VENDIDA si quedaba alguna y se ha descontado; AGOTADA si no quedaba
     *         ninguna
     */
    public ResultadoVenta venderEntrada() {
        // TODO S03: comprobar y actuar deben formar una sola operación. Contrato en
        // README.md.
        ResultadoVenta resultadoVenta;
        semaforo.acquireUninterruptibly();
        try {
            if (entradas > 0) {
                entradas--;
                resultadoVenta = ResultadoVenta.VENDIDA;
            } else {
                resultadoVenta = ResultadoVenta.AGOTADA;
            }
        } finally {
            semaforo.release();
        }
        return resultadoVenta;
    }
}
