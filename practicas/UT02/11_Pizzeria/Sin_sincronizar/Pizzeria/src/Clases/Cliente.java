package Clases;

import java.time.Duration;

public class Cliente implements Runnable {
    private final Mostrador mostrador;
    private int numPizzasComidas = 0;
    private int id;

    public Cliente(int id, Mostrador mostrador) {
        this.id = id;
        this.mostrador = mostrador;
    }

    @Override
    public void run() {
        do {
            if (mostrador.sacar() != null) {
                ++numPizzasComidas;
                System.out.println("Cliente " + id + " retira una pizza del mostrador");
                try {
                    Thread.sleep(Duration.ofSeconds(10));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        } while (!mostrador.getEstadoMostrador());
        System.out.println("Soy el cliente nº" + id + " y me he comido " + numPizzasComidas + " pizzas");
    }

}
