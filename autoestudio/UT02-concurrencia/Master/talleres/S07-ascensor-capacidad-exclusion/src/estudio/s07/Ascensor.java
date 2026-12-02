package estudio.s07;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Ascensor con dos semáforos de papeles distintos:
 *  - plazas: capacidad (tantos permisos como personas caben); se retiene durante el viaje.
 *  - mutex: exclusión (1 permiso) para modificar la lista; se retiene lo mínimo.
 */
public class Ascensor {
    final Semaphore plazas;
    final Semaphore mutex;
    final List<String> pasajeros = new ArrayList<>();

    public Ascensor(Semaphore plazas, Semaphore mutex) {
        this.plazas = plazas;
        this.mutex = mutex;
    }

    /** Ya escrito: copia de la lista leída con el mutex. */
    public List<String> quienesDentro() {
        List<String> copia;
        mutex.acquireUninterruptibly();
        copia = new ArrayList<>(pasajeros);
        mutex.release();
        return copia;
    }

    /** Sube una persona; si está lleno, espera a que haya sitio. */
    public void subir(String nombre) {
        // TODO S07: contrato en README.md. Decide el orden de los dos semáforos.
        throw new UnsupportedOperationException("S07 subir pendiente");
    }

    /** Baja una persona que estaba dentro. */
    public void bajar(String nombre) {
        // TODO S07: contrato en README.md.
        throw new UnsupportedOperationException("S07 bajar pendiente");
    }
}
