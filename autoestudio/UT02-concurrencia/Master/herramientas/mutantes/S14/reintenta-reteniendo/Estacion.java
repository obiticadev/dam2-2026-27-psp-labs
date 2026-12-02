// MUTANTE S14/reintenta-reteniendo: si el intento falla no suelta el permiso de lectura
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
        ResultadoPrestamo resultado = null;
        while (resultado == null) {
            if (cierre.estaCerrado()) {
                resultado = ResultadoPrestamo.CERRADO;
            } else {
                boolean conseguida = false;
                boolean quedanBicis;
                semaforoBicis.acquireUninterruptibly();
                quedanBicis = bicis > 0;
                if (quedanBicis) {
                    if (semaforoBicis.tryAcquire(permisos - 1)) {
                        bicis--;
                        conseguida = true;
                        semaforoBicis.release(permisos - 1);
                    }
                }
                if (conseguida || !quedanBicis) {
                    semaforoBicis.release();
                }
                if (conseguida) {
                    resultado = ResultadoPrestamo.BICI;
                } else if (!quedanBicis) {
                    if (patinetes.prestar()) {
                        resultado = ResultadoPrestamo.PATINETE;
                    } else {
                        Pausa.dormir(PAUSA_REINTENTO_MS);
                    }
                } else {
                    Pausa.dormir(PAUSA_REINTENTO_MS); // quedan bicis pero está ocupado: reintentar
                }
            }
        }
        return resultado;
    }
}
