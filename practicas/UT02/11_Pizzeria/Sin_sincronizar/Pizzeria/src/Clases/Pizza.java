package Clases;

import java.util.ArrayList;
import java.util.List;

import Clases.Enum.Ingrediente;

public class Pizza {
    List<Ingrediente> pizza;

    public Pizza(List<Ingrediente> pizza) {
        this.pizza = new ArrayList<>(pizza);
    }

    @Override
    public String toString() {
        return "Pizza [ingredientes=" + pizza.toString() + "]";
    }

}
