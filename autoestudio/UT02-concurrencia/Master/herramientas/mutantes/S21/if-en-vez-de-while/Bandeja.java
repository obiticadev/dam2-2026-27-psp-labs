// MUTANTE S21/if-en-vez-de-while: comprueba la condición con if
package estudio.s21;

import java.util.ArrayDeque;

/**
 * Bandeja de un comedor: los cocineros meten platos y los camareros los sacan.
 * Monitor = this (métodos synchronized). Los platos salen en el orden en que entraron.
 */
public class Bandeja {
    final int capacidad;
    final ArrayDeque<String> platos = new ArrayDeque<>();

    public Bandeja(int capacidad) {
        this.capacidad = capacidad;
    }

    /** Ya escrito: lectura con el mismo monitor. */
    public synchronized int cuantos() {
        return platos.size();
    }

    /**
     * Mete un plato; si la bandeja está llena, espera dormido hasta que haya hueco.
     *
     * @param plato plato que se añade al final
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    public synchronized void meter(String plato) throws InterruptedException {
        while (platos.size() >= capacidad) {
            wait();
        }
        platos.addLast(plato);
        notifyAll();
    }

    /**
     * Saca el primer plato; si no hay, espera dormido hasta que llegue uno.
     *
     * @return el plato más antiguo (nunca null)
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    public synchronized String sacar() throws InterruptedException {
        String plato;
        if (platos.isEmpty()) {
            wait();
        }
        plato = platos.pollFirst();
        notifyAll();
        return plato;
    }
}
