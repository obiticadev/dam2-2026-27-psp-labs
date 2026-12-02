package estudio.s23;

import java.util.ArrayDeque;
import java.util.concurrent.locks.ReentrantLock;

/** Nevera de una heladería protegida por un ReentrantLock. */
public class Nevera {
    final ReentrantLock cerrojo;
    final int capacidad;
    final Inspector inspector;
    final ArrayDeque<Helado> helados = new ArrayDeque<>();

    public Nevera(int capacidad, ReentrantLock cerrojo, Inspector inspector) {
        this.capacidad = capacidad;
        this.cerrojo = cerrojo;
        this.inspector = inspector;
    }

    /**
     * Intenta guardar un helado sin esperar a que haya hueco.
     *
     * @return true si se guardó; false si estaba llena (no se modifica nada)
     * @throws IllegalStateException si el inspector rechaza el helado (no se guarda)
     */
    public boolean meter(Helado helado) {
        // TODO S23: contrato en README.md. Piensa qué pasa si revisar() lanza.
        throw new UnsupportedOperationException("S23 meter pendiente");
    }

    /**
     * Saca el helado más antiguo sin esperar.
     *
     * @return el helado, o null si la nevera estaba vacía
     */
    public Helado sacar() {
        // TODO S23: contrato en README.md.
        throw new UnsupportedOperationException("S23 sacar pendiente");
    }
}
