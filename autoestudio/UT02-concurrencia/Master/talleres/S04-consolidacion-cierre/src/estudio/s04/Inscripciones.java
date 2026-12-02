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
        // TODO S04: contrato en README.md.
        throw new UnsupportedOperationException("S04 estaCerrado pendiente");
    }

    /** Cierra las inscripciones. Tras volver, ninguna inscripción más puede registrarse. */
    public void cerrar() {
        // TODO S04: contrato en README.md.
        throw new UnsupportedOperationException("S04 cerrar pendiente");
    }

    /**
     * REPARAR: inscribe a un corredor si las inscripciones siguen abiertas.
     *
     * @return true si se ha inscrito; false si ya estaba cerrado
     */
    public boolean inscribirSiAbierto() {
        // REPARAR S04: este código compila y casi siempre funciona. Encuentra el fallo.
        boolean abierto = !estaCerrado();
        if (abierto) {
            semaforo.acquireUninterruptibly();
            inscritos++;
            semaforo.release();
        }
        return abierto;
    }
}
