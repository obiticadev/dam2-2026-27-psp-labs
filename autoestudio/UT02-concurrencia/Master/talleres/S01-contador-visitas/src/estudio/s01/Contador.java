package estudio.s01;

import java.util.concurrent.Semaphore;

/**
 * Contador de visitas compartido por varios hilos.
 *
 * El semáforo llega por constructor (con 1 permiso) para que las pruebas puedan
 * vigilarlo; en un ejercicio de clase lo crearías como atributo. Los atributos
 * no
 * llevan private para que las pruebas, del mismo paquete, puedan
 * inspeccionarlos.
 */
public class Contador {
    final Semaphore semaforo;
    int visitas = 0;

    public Contador(Semaphore semaforo) {
        this.semaforo = semaforo;
    }

    /**
     * Ya escrito y SIN proteger: lo usa Demo para que veas la condición de carrera.
     */
    public void registrarSinProteger() {
        visitas++;
    }

    /**
     * Suma exactamente una visita con acceso exclusivo.
     * Si otro hilo tiene el permiso, espera (no reintenta ni abandona).
     */
    public void registrarVisita() {
        // TODO S01: implementa el contrato de README.md (sección registrarVisita).
        semaforo.acquireUninterruptibly();
        visitas++;
        semaforo.release();
    }

    /**
     * Devuelve el número de visitas leído con el mismo semáforo que protege la
     * escritura.
     *
     * @return visitas registradas en el momento de la lectura
     */
    public int leerVisitas() {
        // TODO S01: implementa el contrato de README.md (sección leerVisitas).
        semaforo.acquireUninterruptibly();
        try {
            return visitas;
        } finally {
            semaforo.release();
        }

    }
}
