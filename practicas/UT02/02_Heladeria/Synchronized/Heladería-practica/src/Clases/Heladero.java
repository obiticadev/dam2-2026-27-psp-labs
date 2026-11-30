package Clases;

import java.util.Random;

public class Heladero implements Runnable {
    private int id;
    private final Random random = new Random();
    private final int NUM_MAX_HELADOS;
    private int numHeladosCreados = 0;
    private final Nevera nevera;

    public Heladero(int id, Nevera nevera) {
        this.id = id;
        this.NUM_MAX_HELADOS = random.nextInt(10, 15);
        this.nevera = nevera;
    }

    public Helado crearHelado() {
        Helado helado = Helado.values()[random.nextInt(Helado.values().length)];
        numHeladosCreados++;
        return helado;
    }

    @Override
    public void run() {
        while (numHeladosCreados < NUM_MAX_HELADOS) {
            Helado helado = crearHelado();
            boolean esMetido = false;
            while ((esMetido = nevera.meterHelado(helado)) != true) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Soy el heladero " + id + " y he insertado un helado de " + helado.name() + " a "
                    + helado.getPrecio());
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println(
                "Soy el heladero " + id + " y he terminado mi trabajo haciendo " + numHeladosCreados + " helados");
        nevera.heladeroTerminado();
    }

}
