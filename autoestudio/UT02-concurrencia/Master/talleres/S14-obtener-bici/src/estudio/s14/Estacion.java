package estudio.s14;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Estación de bicis compartida. Protocolo de N permisos sobre 'bicis'. */
public class Estacion {
    static final long PAUSA_REINTENTO_MS = 50;
    final Semaphore semaforoBicis; // N permisos
    final int permisos;
    final Cierre cierre;
    final Patinetes patinetes;
    int bicis;

    public Estacion(int bicis, Semaphore semaforoBicis, int permisos, Cierre cierre, Patinetes patinetes) {
        this.bicis = bicis;
        this.semaforoBicis = semaforoBicis;
        this.permisos = permisos;
        this.cierre = cierre;
        this.patinetes = patinetes;
    }

    /**
     * Consigue transporte: bici si quedan, patinete si no quedan bicis, o CERRADO.
     *
     * @return BICI, PATINETE o CERRADO según README.md
     */
    public ResultadoPrestamo obtenerBici() {
        // TODO S14: contrato en README.md. Usa cierre.estaCerrado() y patinetes.prestar().
        throw new UnsupportedOperationException("S14 obtenerBici pendiente");
    }
}
