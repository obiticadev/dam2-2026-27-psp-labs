package Clases;

import java.util.ArrayDeque;
import java.util.Deque;

public class LadronNoche implements Runnable {
    private Deque<String> listaArmas = new ArrayDeque<>();
    private final Herreria herreria;

    public LadronNoche(Herreria herreria) {
        this.herreria = herreria;
    }

    public void robarTodo() {
        listaArmas.addAll(herreria.retirarTodo());
    }

    @Override
    public void run() {
        while (!Guardia.getEsDespierto()) {
            robarTodo();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
