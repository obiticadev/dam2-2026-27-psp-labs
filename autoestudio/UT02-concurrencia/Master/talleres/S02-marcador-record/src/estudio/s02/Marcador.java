package estudio.s02;

import java.util.concurrent.Semaphore;

/**
 * Marcador de récord de una recreativa en la que juegan varios jugadores a la
 * vez.
 */
public class Marcador {
    final Semaphore semaforo; // 1 permiso
    int record = 0;

    public Marcador(Semaphore semaforo) {
        this.semaforo = semaforo;
    }

    /** @return el récord actual, leído con el semáforo */
    public int leerRecord() {
        // TODO S02: contrato en README.md.
        semaforo.acquireUninterruptibly();
        try {
            return record;
        } finally {
            semaforo.release();
        }
    }

    /**
     * Propone una puntuación como récord.
     *
     * @param puntos puntuación obtenida (>= 0)
     * @return NUEVO_RECORD si supera estrictamente el récord; NO_SUPERA en otro
     *         caso
     */
    public ResultadoPropuesta proponerRecord(int puntos) {
        // TODO S02: contrato en README.md.
        ResultadoPropuesta resultadoPropuesta = null;
        semaforo.acquireUninterruptibly();
        try {
            if (puntos > record) {
                record = puntos;
                resultadoPropuesta = resultadoPropuesta.NUEVO_RECORD;
            } else {
                resultadoPropuesta = resultadoPropuesta.NO_SUPERA;
            }
            return resultadoPropuesta;
        } finally {
            semaforo.release();
        }
    }
}
