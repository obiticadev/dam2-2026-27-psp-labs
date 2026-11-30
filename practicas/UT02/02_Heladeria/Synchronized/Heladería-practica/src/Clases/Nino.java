package Clases;

public class Nino implements Runnable {
    private final int id;
    private int numHeladosComidos = 0;
    private final Nevera nevera;

    public Nino(int id, Nevera nevera) {
        this.id = id;
        this.nevera = nevera;
    }

    public void conseguirHelado() {
        boolean continuar = true;
        while (continuar) {
            Helado helado = nevera.sacarHelado();
            if (helado != null) {
                numHeladosComidos++;
                System.out.println("Soy el niño " + id + " y me he comido un helado de " + helado.name()
                        + " con un precio de " + helado.getPrecio());
                dormir(2000);
            } else if (nevera.estaCerradaYVacia()) {
                System.out.println("Soy el niño " + id + " y me he comido un total de " + numHeladosComidos
                        + " helados");
                continuar = false;
            } else {
                dormir(500); // vacía pero abierta: espero y reintento
            }
        }
    }

    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run() {
        conseguirHelado();
    }

}
