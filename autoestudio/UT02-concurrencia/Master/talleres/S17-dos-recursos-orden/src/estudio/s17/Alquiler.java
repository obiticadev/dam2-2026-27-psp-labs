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
        // TODO S17: contrato en README.md.
        throw new UnsupportedOperationException("S17 obtenerEquipo pendiente");
    }

    /** Devuelve un casco y una bici. */
    public void devolverEquipo() {
        // TODO S17: contrato en README.md.
        throw new UnsupportedOperationException("S17 devolverEquipo pendiente");
    }
}
