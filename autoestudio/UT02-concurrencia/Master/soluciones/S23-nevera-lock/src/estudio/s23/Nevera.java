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
        boolean metido = false;
        cerrojo.lock();
        try {
            if (helados.size() < capacidad) {
                inspector.revisar(helado); // puede lanzar: el finally libera igualmente
                helados.addLast(helado);
                metido = true;
            }
        } finally {
            cerrojo.unlock();
        }
        return metido;
    }

    /**
     * Saca el helado más antiguo sin esperar.
     *
     * @return el helado, o null si la nevera estaba vacía
     */
    public Helado sacar() {
        Helado helado;
        cerrojo.lock();
        try {
            helado = helados.pollFirst();
        } finally {
            cerrojo.unlock();
        }
        return helado;
    }
}
