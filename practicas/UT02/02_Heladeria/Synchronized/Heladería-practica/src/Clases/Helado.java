package Clases;

public enum Helado {
    NARANJA(0.45),
    LIMÓN(0.50),
    ALMENDRA(1.0),
    NATA(1.10),
    CHOCO(1.3);

    private final double precio;

    Helado(double precio) {
        this.precio = precio;
    }

    public double getPrecio() {
        return this.precio;
    }
}
