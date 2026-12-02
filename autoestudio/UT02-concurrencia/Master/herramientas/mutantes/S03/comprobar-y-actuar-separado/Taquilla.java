// MUTANTE S03/comprobar-y-actuar-separado: libera entre comprobar y descontar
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
     * @return VENDIDA si quedaba alguna y se ha descontado; AGOTADA si no quedaba ninguna
     */
    public ResultadoVenta venderEntrada() {
        ResultadoVenta resultado;
        semaforo.acquireUninterruptibly();
        boolean quedan = entradas > 0;
        semaforo.release();
        semaforo.acquireUninterruptibly();
        if (quedan) {
            entradas--;
            resultado = ResultadoVenta.VENDIDA;
        } else {
            resultado = ResultadoVenta.AGOTADA;
        }
        semaforo.release();
        return resultado;
    }
}
