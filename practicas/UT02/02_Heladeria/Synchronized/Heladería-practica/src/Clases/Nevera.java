package Clases;

import java.util.ArrayDeque;
import java.util.Deque;

public class Nevera {
    private final int MAX_CAPACIDAD = 25;
    private final Deque<Helado> listaHelados = new ArrayDeque<>();
    private boolean estaCerrado = false;
    private final int NUM_HELADEROS;
    private int numHeladerosTerminados = 0;

    public Nevera(int NUM_HELADEROS) {
        this.NUM_HELADEROS = NUM_HELADEROS;
    }

    public synchronized void heladeroTerminado() {
        numHeladerosTerminados++;
        if (numHeladerosTerminados == NUM_HELADEROS) {
            estaCerrado = true;
        }
    }

    public synchronized boolean meterHelado(Helado helado) {
        boolean esMetido = false;
        if (listaHelados.size() < MAX_CAPACIDAD) {
            listaHelados.push(helado);
            esMetido = true;
        }
        return esMetido;
    }

    public synchronized Helado sacarHelado() {
        return listaHelados.pollLast(); // null si está vacía, sin esperar
    }

    public synchronized boolean estaCerradaYVacia() {
        return estaCerrado && listaHelados.isEmpty();
    }
}
