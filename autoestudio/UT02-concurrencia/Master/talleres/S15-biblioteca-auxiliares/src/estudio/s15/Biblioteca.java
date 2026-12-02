package estudio.s15;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/**
 * Préstamo de portátiles. Tres recursos con sus semáforos:
 *  - portatiles: protocolo de N permisos.
 *  - cerrada: protocolo de N permisos (cerrar() ya está escrito).
 *  - tablets: un mutex de 1 permiso (la alternativa).
 */
public class Biblioteca {
    static final long PAUSA_MS = 40;
    final Semaphore semaforoPortatiles;
    final Semaphore semaforoCierre;
    final Semaphore mutexTablets;
    final int permisos;
    int portatiles;
    int tablets;
    boolean cerrada = false;

    public Biblioteca(int portatiles, int tablets, Semaphore semaforoPortatiles, Semaphore semaforoCierre,
            Semaphore mutexTablets, int permisos) {
        this.portatiles = portatiles;
        this.tablets = tablets;
        this.semaforoPortatiles = semaforoPortatiles;
        this.semaforoCierre = semaforoCierre;
        this.mutexTablets = mutexTablets;
        this.permisos = permisos;
    }

    /** Ya escrito: patrón B sobre la bandera de cierre. */
    public void cerrar() {
        semaforoCierre.acquireUninterruptibly(permisos);
        cerrada = true;
        semaforoCierre.release(permisos);
    }

    /** @return true si la biblioteca ha cerrado (lectura con 1 permiso de cierre) */
    public boolean haCerrado() {
        // TODO S15
        throw new UnsupportedOperationException("S15 haCerrado pendiente");
    }

    /** Un único intento con el protocolo de N permisos. @return RETIRADO, OCUPADO o AGOTADO */
    public IntentoPortatil intentarRetirarPortatil() {
        // TODO S15
        throw new UnsupportedOperationException("S15 intentarRetirarPortatil pendiente");
    }

    /** @return true si se ha prestado una tablet; false si no quedaba ninguna */
    public boolean prestarTablet() {
        // TODO S15
        throw new UnsupportedOperationException("S15 prestarTablet pendiente");
    }

    /** Recorrido completo: PORTATIL, TABLET o CERRADA. */
    public ResultadoBiblioteca obtenerPortatil() {
        // TODO S15: decide tú cómo usar los auxiliares.
        throw new UnsupportedOperationException("S15 obtenerPortatil pendiente");
    }
}
