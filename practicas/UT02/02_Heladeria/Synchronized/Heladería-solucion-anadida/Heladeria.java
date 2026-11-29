import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Solución añadida: cierre natural, cinco productores y diez consumidores. */
public class Heladeria {
    record Helado(String sabor, int centimos) { }
    static final String[] SABORES = {"naranja", "limón", "almendra", "nata", "chocolate"};

    static class Nevera {
        private final ArrayDeque<Helado> datos = new ArrayDeque<>();
        private final int capacidad;
        private int activos = 5;
        private int fabricados, consumidos, maximo;

        Nevera(int capacidad) { this.capacidad = capacidad; }

        synchronized void poner(Helado helado) throws InterruptedException {
            while (datos.size() == capacidad) wait();
            datos.addLast(helado);
            fabricados++;
            maximo = Math.max(maximo, datos.size());
            notifyAll();
        }

        synchronized Helado sacar() throws InterruptedException {
            while (datos.isEmpty() && activos > 0) wait();
            if (datos.isEmpty()) return null; // Cierre y cola agotada, de forma atómica.
            Helado helado = datos.removeFirst();
            consumidos++;
            notifyAll();
            return helado;
        }

        synchronized void finProductor() {
            activos--;
            notifyAll(); // Los niños vacíos deben enterarse del último cierre.
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // --rapido conserva la lógica y reduce SOLO las pausas para las pruebas.
        int unidadMs = args.length > 0 && args[0].equals("--rapido") ? 1 : 1000;
        int capacidad = java.util.Arrays.asList(args).contains("--capacidad=1") ? 1 : 25;
        Nevera nevera = new Nevera(capacidad);
        List<Thread> hilos = new ArrayList<>();
        int esperados = 0;
        Random plan = new Random(27);
        for (int p = 0; p < 5; p++) {
            int cantidad = 1 + plan.nextInt(5);
            int semilla = p;
            esperados += cantidad;
            hilos.add(new Thread(() -> {
                Random azar = new Random(semilla);
                try {
                    for (int i = 0; i < cantidad; i++) {
                        nevera.poner(new Helado(SABORES[azar.nextInt(5)], 45 + azar.nextInt(256)));
                        Thread.sleep((long) unidadMs * (1 + azar.nextInt(5)));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally { nevera.finProductor(); }
            }, "Heladero-" + p));
        }
        for (int n = 0; n < 10; n++) {
            int semilla = 100 + n;
            hilos.add(new Thread(() -> {
                Random azar = new Random(semilla);
                try {
                    Helado helado;
                    while ((helado = nevera.sacar()) != null) {
                        System.out.println(Thread.currentThread().getName() + ": "
                                + helado.sabor() + " " + helado.centimos() + " céntimos");
                        Thread.sleep((long) unidadMs * (1 + azar.nextInt(5)));
                    }
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }, "Niño-" + n));
        }
        for (Thread hilo : hilos) hilo.start();
        for (Thread hilo : hilos) hilo.join();
        if (nevera.fabricados != esperados || nevera.consumidos != esperados
                || !nevera.datos.isEmpty() || nevera.maximo > capacidad || nevera.activos != 0)
            throw new AssertionError("Conservación o cierre incorrectos");
        System.out.println("Fabricados=" + esperados + "; consumidos=" + nevera.consumidos);
        System.out.println("FIN: nevera vacía y todos los hilos terminados");
    }
}
