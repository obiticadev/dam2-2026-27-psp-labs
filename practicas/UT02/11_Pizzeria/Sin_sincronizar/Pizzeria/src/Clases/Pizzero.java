package Clases;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import Clases.Enum.Ingrediente;

public class Pizzero implements Runnable {

    private final Nevera nevera;
    private final Mostrador mostrador;
    private int id;
    private int numPizzas = 0;

    public Pizzero(int id, Nevera nevera, Mostrador mostrador) {
        this.id = id;
        this.nevera = nevera;
        this.mostrador = mostrador;
    }

    @Override
    public void run() {
        List<Ingrediente> ingredientesPizza = new ArrayList<>();
        Ingrediente ingrediente;
        boolean seguirTrabajando = true;

        while (seguirTrabajando
                && (ingrediente = nevera.sacarIngrediente()) != null) {

            ingredientesPizza.add(ingrediente);

            if (ingredientesPizza.size() == 5) {
                Pizza pizza = new Pizza(ingredientesPizza);

                try {
                    Thread.sleep(Duration.ofSeconds(5));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                seguirTrabajando = mostrador.meter(pizza);

                if (seguirTrabajando) {
                    ++numPizzas;
                    System.out.println(
                            "Soy el pizzero " + id + " y he entregado una pizza");
                }

                ingredientesPizza.clear();
            }
        }

        if (seguirTrabajando
                && !nevera.getCerrada()
                && !ingredientesPizza.isEmpty()) {

            Pizza pizza = new Pizza(ingredientesPizza);

            try {
                Thread.sleep(Duration.ofSeconds(5));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (mostrador.meter(pizza)) {
                ++numPizzas;
            }
        }

        System.out.println("He terminado, soy el pizzero nº"
                + id + " y he entregado " + numPizzas + " pizzas");
    }

}
