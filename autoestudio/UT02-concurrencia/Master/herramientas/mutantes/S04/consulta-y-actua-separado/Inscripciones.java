// MUTANTE S04/consulta-y-actua-separado: la versión original a reparar
package estudio.s04;

import java.util.concurrent.Semaphore;

/** Inscripciones a una carrera que se cierran a una hora. Todo con un semáforo de 1 permiso. */
public class Inscripciones {
    final Semaphore semaforo; // 1 permiso
    boolean cerrado = false;
    int inscritos = 0;

    public Inscripciones(Semaphore semaforo) {
        this.semaforo = semaforo;
    }

    /** @return true si las inscripciones están cerradas */
    public boolean estaCerrado() {
        boolean valor;
        semaforo.acquireUninterruptibly();
        valor = cerrado;
        semaforo.release();
        return valor;
    }

    /** Cierra las inscripciones. Tras volver, ninguna inscripción más puede registrarse. */
    public void cerrar() {
        semaforo.acquireUninterruptibly();
        cerrado = true;
        semaforo.release();
    }

    /**
     * REPARAR: inscribe a un corredor si las inscripciones siguen abiertas.
     *
     * @return true si se ha inscrito; false si ya estaba cerrado
     */
    public boolean inscribirSiAbierto() {
        boolean abierto = !estaCerrado();
        if (abierto) {
            semaforo.acquireUninterruptibly();
            inscritos++;
            semaforo.release();
        }
        return abierto;
    }
}
