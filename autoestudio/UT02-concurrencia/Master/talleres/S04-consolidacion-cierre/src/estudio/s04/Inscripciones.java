package estudio.s04;

import java.util.concurrent.Semaphore;

/**
 * Inscripciones a una carrera que se cierran a una hora. Todo con un semáforo
 * de 1 permiso.
 */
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
        boolean estado;
        semaforo.acquireUninterruptibly();
        try {
            estado = cerrado;
        } finally {
            semaforo.release();
        }
        return estado;

    }

    /**
     * Cierra las inscripciones. Tras volver, ninguna inscripción más puede
     * registrarse.
     */
    public void cerrar() {
        // TODO S04: contrato en README.md.
        semaforo.acquireUninterruptibly();
        try {
            cerrado = true;
        } finally {
            semaforo.release();
        }
    }

    /**
     * REPARAR: inscribe a un corredor si las inscripciones siguen abiertas.
     *
     * @return true si se ha inscrito; false si ya estaba cerrado
     */
    public boolean inscribirSiAbierto() {
        // REPARAR S04: este código compila y casi siempre funciona. Encuentra el fallo.
        boolean inscrito = false;
        semaforo.acquireUninterruptibly();
        try {
            if (!cerrado) {
                inscritos++;
                semaforo.release();
                inscrito = true;
            }
        } finally {
            semaforo.release();
        }
        return inscrito;
    }
}
