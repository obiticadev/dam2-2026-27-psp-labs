// MUTANTE S17/consume-a-medias: consume el casco aunque no haya bici
package estudio.s17;

import java.util.concurrent.Semaphore;

/**
 * Alquiler de bicis: cada cliente necesita casco Y bici. Cada recurso tiene su mutex.
 * Orden acordado para TODOS los métodos: primero cascos, después bicis.
 */
public class Alquiler {
    final Semaphore mutexCascos;
    final Semaphore mutexBicis;
    int cascos;
    int bicis;

    public Alquiler(int cascos, int bicis, Semaphore mutexCascos, Semaphore mutexBicis) {
        this.cascos = cascos;
        this.bicis = bicis;
        this.mutexCascos = mutexCascos;
        this.mutexBicis = mutexBicis;
    }

    /** @return EQUIPO si había casco y bici (consume ambos); SIN_EQUIPO si faltaba alguno */
    public ResultadoEquipo obtenerEquipo() {
        ResultadoEquipo resultado;
        mutexCascos.acquireUninterruptibly();
        mutexBicis.acquireUninterruptibly();
        if (cascos > 0) {
            cascos--;
        }
        if (cascos >= 0 && bicis > 0) {
            bicis--;
            resultado = ResultadoEquipo.EQUIPO;
        } else {
            resultado = ResultadoEquipo.SIN_EQUIPO;
        }
        mutexBicis.release();
        mutexCascos.release();
        return resultado;
    }

    /** Devuelve un casco y una bici. */
    public void devolverEquipo() {
        mutexCascos.acquireUninterruptibly(); // mismo orden que obtenerEquipo
        mutexBicis.acquireUninterruptibly();
        cascos++;
        bicis++;
        mutexBicis.release();
        mutexCascos.release();
    }
}
