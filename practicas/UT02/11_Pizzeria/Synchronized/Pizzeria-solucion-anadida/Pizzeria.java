import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Referencia añadida a partir de la imagen del aula 222948; no es solución oficial. */
public class Pizzeria {
    enum Ingrediente { CHORIZO, QUESO, JAMON, PINA }
    record Pizza(int pizzero, List<Ingrediente> ingredientes) { }

    static class Refrigerador {
        private final ArrayDeque<Ingrediente> ingredientes = new ArrayDeque<>();
        private boolean cerrado;
        private int recogidos;

        Refrigerador(int cantidad) {
            if (cantidad < 0 || cantidad > 500) throw new IllegalArgumentException("Capacidad 0–500");
            Random azar = new Random(27);
            for (int i = 0; i < cantidad; i++)
                ingredientes.addLast(Ingrediente.values()[azar.nextInt(4)]);
        }

        synchronized Ingrediente cogerUno() {
            // Tras el cierre no se consulta ni modifica la colección.
            if (cerrado) return null;
            Ingrediente ingrediente = ingredientes.pollFirst();
            if (ingrediente != null) recogidos++;
            return ingrediente;
        }

        synchronized List<Ingrediente> retirarYCerrar() {
            cerrado = true; // Cierre y retirada son una única operación protegida.
            List<Ingrediente> camion = new ArrayList<>(ingredientes);
            ingredientes.clear();
            return camion;
        }
    }

    static class Mostradores {
        private final List<ArrayDeque<Pizza>> colas = new ArrayList<>();
        private int activos = 5;
        private int fabricadas, comidas, usados;

        Mostradores() {
            for (int i = 0; i < 5; i++) colas.add(new ArrayDeque<>());
        }

        synchronized void publicar(Pizza pizza) {
            if (pizza.ingredientes().isEmpty() || pizza.ingredientes().size() > 5)
                throw new AssertionError("Pizza inválida");
            colas.get(pizza.pizzero()).addLast(pizza);
            fabricadas++;
            usados += pizza.ingredientes().size();
            notifyAll();
        }

        synchronized Pizza coger() throws InterruptedException {
            while (vacios() && activos > 0) wait();
            if (vacios()) return null;
            for (ArrayDeque<Pizza> cola : colas) {
                Pizza pizza = cola.pollFirst();
                if (pizza != null) { comidas++; return pizza; }
            }
            throw new AssertionError("Estado imposible bajo el monitor");
        }

        private boolean vacios() { return colas.stream().allMatch(ArrayDeque::isEmpty); }
        synchronized void finPizzero() { activos--; notifyAll(); }
    }

    public static void main(String[] args) throws InterruptedException {
        // Sin argumentos: las cifras del enunciado. Los parámetros son variantes de prueba.
        int cantidad = args.length > 0 ? Integer.parseInt(args[0]) : 500;
        int cierreMs = args.length > 1 ? Integer.parseInt(args[1]) : 30_000;
        int pausaMs = args.length > 2 ? Integer.parseInt(args[2]) : 100;
        if (cierreMs < 0 || pausaMs < 0) throw new IllegalArgumentException("Tiempo negativo");
        Refrigerador nevera = new Refrigerador(cantidad); // Reparto antes de arrancar pizzeros.
        Mostradores mostradores = new Mostradores();
        List<Thread> hilos = new ArrayList<>();
        List<Ingrediente> camion = new ArrayList<>(); // Solo lo escribe el repartidor.
        Thread repartidor = new Thread(() -> {
            try {
                Thread.sleep(cierreMs);
                camion.addAll(nevera.retirarYCerrar());
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "Repartidor");
        for (int i = 0; i < 5; i++) {
            int numero = i;
            hilos.add(new Thread(() -> {
                try {
                    boolean terminar = false;
                    while (!terminar) {
                        List<Ingrediente> propios = new ArrayList<>();
                        for (int n = 0; n < 5 && !terminar; n++) { // sin break: sale por la condición
                            Ingrediente ingrediente = nevera.cogerUno();
                            if (ingrediente == null) {
                                terminar = true;
                            } else {
                                propios.add(ingrediente); // Se retiran de uno en uno, no lotes de cinco.
                                Thread.sleep(pausaMs);
                            }
                        }
                        if (!propios.isEmpty())
                            mostradores.publicar(new Pizza(numero, List.copyOf(propios)));
                    }
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                finally { mostradores.finPizzero(); }
            }, "Pizzero-" + i));
        }
        for (int i = 0; i < 10; i++) {
            hilos.add(new Thread(() -> {
                try {
                    Pizza pizza;
                    while ((pizza = mostradores.coger()) != null)
                        System.out.println(Thread.currentThread().getName() + " consume del pizzero "
                                + pizza.pizzero() + " una pizza de " + pizza.ingredientes().size());
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }, "Cliente-" + i));
        }
        repartidor.start();
        for (Thread hilo : hilos) hilo.start();
        for (Thread hilo : hilos) hilo.join();
        repartidor.join();
        if (camion.size() > 500 || nevera.recogidos + camion.size() != cantidad
                || mostradores.usados != nevera.recogidos
                || mostradores.fabricadas != mostradores.comidas
                || mostradores.activos != 0 || !mostradores.vacios())
            throw new AssertionError("Conservación o cierre incorrectos");
        System.out.println("Ingredientes iniciales=" + cantidad + "; usados=" + mostradores.usados
                + "; camion=" + camion.size());
        System.out.println("Pizzas fabricadas=" + mostradores.fabricadas + "; comidas=" + mostradores.comidas);
        System.out.println("FIN: refrigerador cerrado, mostradores vacíos y 16 hilos terminados");
    }
}
