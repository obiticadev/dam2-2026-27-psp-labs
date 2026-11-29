import java.util.Stack;

// Plantilla synchronized: mismo problema que PlantillaLock, esperando con wait()/notifyAll().
public class PlantillaSynchronized {                           // == Main.java
    public static void main(String[] args) throws InterruptedException {
        int productores = 2, consumidores = 3;
        Nevera nevera = new Nevera(productores);
        Thread[] hilos = new Thread[productores + consumidores];
        for (int i = 0; i < productores; i++) hilos[i] = new Thread(new Heladero(nevera));
        for (int i = 0; i < consumidores; i++) hilos[productores + i] = new Thread(new Nino(nevera));
        for (Thread t : hilos) t.start();
        for (Thread t : hilos) t.join();                       // solo para comprobar el balance
        System.out.println("FIN: sacados=" + nevera.getSacados() + " de 20");
    }
}

class Nevera {                                                 // == Nevera.java: el monitor
    static final Integer FIN = -1;
    private static final int MAX = 5;
    private final Stack<Integer> pila = new Stack<>();
    private int productoresVivos, sacados;

    Nevera(int productores) { productoresVivos = productores; }

    synchronized void meter(int dato) throws InterruptedException {
        while (pila.size() >= MAX) wait();                     // while, nunca if
        pila.push(dato);
        notifyAll();                                           // despierta a los que esperan "vacío"
    }

    synchronized Integer sacar() throws InterruptedException {
        while (pila.isEmpty() && productoresVivos > 0) wait();
        if (pila.isEmpty()) return FIN;                        // vacío y sin productores: fin
        sacados++;
        Integer dato = pila.pop();
        notifyAll();                                           // despierta a los que esperan "lleno"
        return dato;
    }

    synchronized void productorTermina() { productoresVivos--; notifyAll(); } // avisar a los que esperan
    synchronized int getSacados() { return sacados; }
}

class Heladero implements Runnable {                           // == Heladero.java
    private final Nevera nevera;
    Heladero(Nevera nevera) { this.nevera = nevera; }
    public void run() {
        try {
            for (int i = 1; i <= 10; i++) { nevera.meter(i); Thread.sleep(5); }
        } catch (InterruptedException e) { }
        nevera.productorTermina();
    }
}

class Nino implements Runnable {                               // == Niño.java
    private final Nevera nevera;
    Nino(Nevera nevera) { this.nevera = nevera; }
    public void run() {
        try {
            while (nevera.sacar() != Nevera.FIN) Thread.sleep(5);
        } catch (InterruptedException e) { }
    }
}
