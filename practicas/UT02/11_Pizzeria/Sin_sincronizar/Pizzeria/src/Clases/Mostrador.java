package Clases;

import java.util.ArrayDeque;
import java.util.Deque;

public class Mostrador {
    private final Deque<Pizza> pizzas = new ArrayDeque<>();
    private final Nevera nevera;
    private boolean mostradorCerrado = false;

    public Mostrador(Nevera nevera) {
        this.nevera = nevera;
    }

    public synchronized boolean getEstadoMostrador() {
        return mostradorCerrado;
    }

    public synchronized boolean meter(Pizza pizza) {
        if (mostradorCerrado) {
            return false;
        }
        pizzas.addLast(pizza);
        notifyAll();
        return true;
    }

    public synchronized void cerrarMostrador() {
        if (nevera.getCerrada()) {
            mostradorCerrado = true;
            notifyAll();
        }
    }

    public synchronized Pizza sacar() {
        Pizza pizza = null;
        while (pizzas.isEmpty() && !mostradorCerrado) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (!pizzas.isEmpty()) {
            if (!mostradorCerrado) {
                pizza = pizzas.pollFirst();
            }
        }
        return pizza;
    }

}
