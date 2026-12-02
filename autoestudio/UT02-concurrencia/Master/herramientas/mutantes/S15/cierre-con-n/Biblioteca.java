// MUTANTE S15/cierre-con-n: haCerrado pide todos los permisos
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
        boolean valor;
        semaforoCierre.acquireUninterruptibly(permisos);
        valor = cerrada;
        semaforoCierre.release(permisos);
        return valor;
    }

    /** Un único intento con el protocolo de N permisos. @return RETIRADO, OCUPADO o AGOTADO */
    public IntentoPortatil intentarRetirarPortatil() {
        IntentoPortatil intento;
        semaforoPortatiles.acquireUninterruptibly();
        if (portatiles == 0) {
            intento = IntentoPortatil.AGOTADO;
        } else if (semaforoPortatiles.tryAcquire(permisos - 1)) {
            portatiles--;
            intento = IntentoPortatil.RETIRADO;
            semaforoPortatiles.release(permisos - 1);
        } else {
            intento = IntentoPortatil.OCUPADO;
        }
        semaforoPortatiles.release();
        return intento;
    }

    /** @return true si se ha prestado una tablet; false si no quedaba ninguna */
    public boolean prestarTablet() {
        boolean prestada = false;
        mutexTablets.acquireUninterruptibly();
        if (tablets > 0) {
            tablets--;
            prestada = true;
        }
        mutexTablets.release();
        return prestada;
    }

    /** Recorrido completo: PORTATIL, TABLET o CERRADA. */
    public ResultadoBiblioteca obtenerPortatil() {
        ResultadoBiblioteca resultado = null;
        while (resultado == null) {
            if (haCerrado()) {
                resultado = ResultadoBiblioteca.CERRADA;
            } else {
                IntentoPortatil intento = intentarRetirarPortatil();
                if (intento == IntentoPortatil.RETIRADO) {
                    resultado = ResultadoBiblioteca.PORTATIL;
                } else if (intento == IntentoPortatil.AGOTADO && prestarTablet()) {
                    resultado = ResultadoBiblioteca.TABLET;
                } else {
                    Pausa.dormir(PAUSA_MS); // ocupado, o agotado sin tablets: reintentar sin permisos
                }
            }
        }
        return resultado;
    }
}
