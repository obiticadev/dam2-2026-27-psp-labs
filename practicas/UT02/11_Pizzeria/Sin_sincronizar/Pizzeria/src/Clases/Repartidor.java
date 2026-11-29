package Clases;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import Clases.Enum.Ingrediente;

public class Repartidor implements Runnable {
    private final Nevera nevera;
    private final Mostrador mostrador;
    private final int MAX_CAPACIDAD = 500;
    private Ingrediente[] variedadDeIngrediente;
    private Deque<Ingrediente> listaDelCamion = new ArrayDeque<>(500);

    public Repartidor(Nevera nevera, Mostrador mostrador) {
        this.nevera = nevera;
        this.mostrador = mostrador;
        variedadDeIngrediente = Ingrediente.values();
    }

    public void cargarCamion() {
        Random random = new Random();
        Ingrediente ingrediente;
        for (int i = 0; i < MAX_CAPACIDAD; i++) {
            ingrediente = variedadDeIngrediente[random.nextInt(variedadDeIngrediente.length)];
            listaDelCamion.push(ingrediente);
        }
    }

    public void repartirEn(Nevera refrigerador) {
        Ingrediente ingrediente;
        while ((ingrediente = listaDelCamion.peekFirst()) != null) {
            refrigerador.guardarIngrediente(ingrediente);
            listaDelCamion.removeFirst();
        }
    }

    public Deque<Ingrediente> getListaDelCamion() {
        return listaDelCamion;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(Duration.ofSeconds(30));
            listaDelCamion.addAll(nevera.cerrarYVaciar());
            mostrador.cerrarMostrador();
            System.out.println("Soy el repartidor y esto se cierra aquí");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
