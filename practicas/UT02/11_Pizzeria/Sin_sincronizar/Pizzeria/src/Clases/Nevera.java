package Clases;

import java.util.ArrayDeque;
import java.util.Deque;

import Clases.Enum.Ingrediente;

public class Nevera {
    private boolean cerrada = false;
    private final int MAX_CAPACIDAD = 500;
    private Deque<Ingrediente> contenidoDelRefrigerador;

    public Nevera() {
        this.contenidoDelRefrigerador = new ArrayDeque<>();
    }

    public boolean guardarIngrediente(Ingrediente ingrediente) {
        if (contenidoDelRefrigerador.size() < MAX_CAPACIDAD) {
            contenidoDelRefrigerador.push(ingrediente);
            return true;
        }
        return false;
    }

    public synchronized Ingrediente sacarIngrediente() {
        if (cerrada) {
            return null;
        }
        if (contenidoDelRefrigerador.size() > 0) {
            return contenidoDelRefrigerador.pollFirst();
        }
        return null;
    }

    public synchronized boolean getCerrada() {
        return cerrada;
    }

    public synchronized Deque<Ingrediente> cerrarYVaciar() {
        cerrada = true;
        Deque<Ingrediente> retirados = new ArrayDeque<>(contenidoDelRefrigerador);
        contenidoDelRefrigerador.clear();
        return retirados;
    }

}
