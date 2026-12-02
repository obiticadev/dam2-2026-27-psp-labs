package estudio.s11;

import java.util.concurrent.Semaphore;

/**
 * Dispensador de cápsulas compartido por N hilos.
 * Protocolo: leer = 1 permiso; modificar = los N permisos (1 + los N-1 restantes).
 * Solo funciona si TODAS las escrituras toman los N.
 */
public class Dispensador {
    final Semaphore semaforo; // creado con 'permisos' permisos
    final int permisos;       // N
    final int capacidad;
    int unidades;

    public Dispensador(int capacidad, int unidades, Semaphore semaforo, int permisos) {
        this.capacidad = capacidad;
        this.unidades = unidades;
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    /** Ya escrito. Patrón A de la chuleta: leer con 1 permiso. */
    public int leerUnidades() {
        int valor;
        semaforo.acquireUninterruptibly();
        valor = unidades;
        semaforo.release();
        return valor;
    }

    /**
     * Un único intento de meter una unidad.
     *
     * @return HECHO, LLENO u OCUPADO según README.md
     */
    public ResultadoIntento meter() {
        // TODO S11: leer con 1 permiso; ampliar a N solo si hace falta modificar.
        throw new UnsupportedOperationException("S11 meter pendiente");
    }

    /**
     * Un único intento de sacar una unidad.
     *
     * @return HECHO, VACIO u OCUPADO según README.md
     */
    public ResultadoIntento sacar() {
        // TODO S11: simétrico a meter, con su propia condición.
        throw new UnsupportedOperationException("S11 sacar pendiente");
    }
}
