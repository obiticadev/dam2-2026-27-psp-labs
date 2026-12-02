// MUTANTE S02/comparar-y-asignar-separado: libera entre comparar y asignar
package estudio.s02;

import java.util.concurrent.Semaphore;

/** Marcador de récord de una recreativa en la que juegan varios jugadores a la vez. */
public class Marcador {
    final Semaphore semaforo; // 1 permiso
    int record = 0;

    public Marcador(Semaphore semaforo) {
        this.semaforo = semaforo;
    }

    /** @return el récord actual, leído con el semáforo */
    public int leerRecord() {
        int valor;
        semaforo.acquireUninterruptibly();
        valor = record;
        semaforo.release();
        return valor;
    }

    /**
     * Propone una puntuación como récord.
     *
     * @param puntos puntuación obtenida (>= 0)
     * @return NUEVO_RECORD si supera estrictamente el récord; NO_SUPERA en otro caso
     */
    public ResultadoPropuesta proponerRecord(int puntos) {
        ResultadoPropuesta resultado;
        semaforo.acquireUninterruptibly();
        boolean supera = puntos > record;
        semaforo.release();
        semaforo.acquireUninterruptibly();
        if (supera) {
            record = puntos;
            resultado = ResultadoPropuesta.NUEVO_RECORD;
        } else {
            resultado = ResultadoPropuesta.NO_SUPERA;
        }
        semaforo.release();
        return resultado;
    }
}
