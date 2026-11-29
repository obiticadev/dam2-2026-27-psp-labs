package Clases;

import java.util.Random;

public class Herrero implements Runnable {
    private int id;
    private final Random random = new Random();
    private final Herreria herreria;
    private final Ciclo ciclo;

    public Herrero(int id, Herreria herreria, Ciclo ciclo) {
        this.id = id;
        this.herreria = herreria;
        this.ciclo = ciclo;

    }

    public String forjarArma() {
        return herreria.getListaArmas()[random.nextInt(herreria.getListaArmas().length)];
    }

    @Override
    public void run() {
        String armaPendiente = null;
        while (!Guardia.getEsDespierto()) {
            if (ciclo.getEstadoDelDia()) {
                // Fabricar y guardar
                if (armaPendiente == null) {
                    armaPendiente = forjarArma();
                    try {
                        Thread.sleep(random.nextInt(200, 401));
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                if (herreria.meter(armaPendiente)) {
                    System.out.println("Herrero " + id + " deposita " + armaPendiente);
                    armaPendiente = null;
                }
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
