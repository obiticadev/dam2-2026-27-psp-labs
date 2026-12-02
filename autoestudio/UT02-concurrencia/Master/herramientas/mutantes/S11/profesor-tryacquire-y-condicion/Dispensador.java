// MUTANTE S11/profesor-tryacquire-y-condicion: if (tryAcquire(N-1) && hayHueco): si acierta el intento y no hay hueco, pierde N-1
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
        ResultadoIntento resultado;
        semaforo.acquireUninterruptibly();              // 1: leer
        if (semaforo.tryAcquire(permisos - 1) && unidades < capacidad) {
            if (true) {
                unidades++;
                resultado = ResultadoIntento.HECHO;
                semaforo.release(permisos - 1);
            } else {
                resultado = ResultadoIntento.OCUPADO;
            }
        } else {
            resultado = ResultadoIntento.LLENO;
        }
        semaforo.release();                             // el de lectura, en todos los caminos
        return resultado;
    }

    /**
     * Un único intento de sacar una unidad.
     *
     * @return HECHO, VACIO u OCUPADO según README.md
     */
    public ResultadoIntento sacar() {
        ResultadoIntento resultado;
        semaforo.acquireUninterruptibly();
        if (unidades > 0) {
            if (semaforo.tryAcquire(permisos - 1)) {
                unidades--;
                resultado = ResultadoIntento.HECHO;
                semaforo.release(permisos - 1);
            } else {
                resultado = ResultadoIntento.OCUPADO;
            }
        } else {
            resultado = ResultadoIntento.VACIO;
        }
        semaforo.release();
        return resultado;
    }
}
