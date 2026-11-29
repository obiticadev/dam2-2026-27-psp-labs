package Clases;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class LadronDia implements Runnable {
    private Random random = new Random();
    private Deque<String> listaArmas = new ArrayDeque<>();
    private final Herreria herreria;

    public LadronDia(Herreria herreria) {
        this.herreria = herreria;
    }

    @Override
    public void run() {
        while (!Guardia.getEsDespierto()) {
            try {
                Thread.sleep(random.nextInt(700, 801));
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            String arma = herreria.retirar();

            if (arma != null) {
                listaArmas.push(arma);
            }
        }
    }

}
