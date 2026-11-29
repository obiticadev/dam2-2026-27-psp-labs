import java.util.ArrayDeque;
import java.util.Random;

/** Variante añadida V2 con cierre natural en vez de depender de un demonio. */
public class Bomboneria {
    record Bombon(int id, String sabor) { }
    static class Bombonera {
        final ArrayDeque<Bombon> datos = new ArrayDeque<>();
        int chefs = 2, producidos, comidos, maximo;
        boolean lista;
        synchronized void poner(Bombon bombon) throws InterruptedException {
            while (lista) wait();
            datos.addLast(bombon);
            producidos++;
            maximo = Math.max(maximo, datos.size());
            System.out.println(Thread.currentThread().getName() + " mete " + bombon);
            if (datos.size() == 12) { lista = true; notifyAll(); }
        }
        synchronized void finChef() {
            chefs--;
            if (!datos.isEmpty()) lista = true; // También se entrega un lote parcial.
            notifyAll();
        }
        synchronized boolean comerLote() throws InterruptedException {
            while (!lista && chefs > 0) wait();
            if (datos.isEmpty() && chefs == 0) return false;
            while (!datos.isEmpty()) {
                System.out.println("Zampa saca " + datos.removeFirst());
                comidos++;
            }
            lista = false;
            notifyAll();
            return true;
        }
    }
    public static void main(String[] args) throws InterruptedException {
        Random azar = new Random(args.length > 0 ? Long.parseLong(args[0]) : 27);
        int[] cantidades = {azar.nextInt(100), azar.nextInt(100)};
        Bombonera caja = new Bombonera();
        Thread[] chefs = new Thread[2];
        for (int i = 0; i < 2; i++) {
            int numero = i;
            chefs[i] = new Thread(() -> {
                String[] sabores = {"fresa", "coco", "cacao", "frambuesa"};
                Random saboresAzar = new Random(numero);
                try {
                    for (int p = 0; p < cantidades[numero]; p++)
                        caja.poner(new Bombon(100 * (numero + 1) + p, sabores[saboresAzar.nextInt(4)]));
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                finally { caja.finChef(); }
            }, "Chef-" + i);
        }
        Thread zampa = new Thread(() -> {
            try { while (caja.comerLote()) { } }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "Zampa");
        zampa.start();
        for (Thread chef : chefs) chef.start();
        for (Thread chef : chefs) chef.join();
        zampa.join();
        int total = cantidades[0] + cantidades[1];
        if (caja.producidos != total || caja.comidos != total || caja.maximo > 12
                || !caja.datos.isEmpty() || caja.chefs != 0) throw new AssertionError("Balance");
        // El número es evidencia de prueba, no un requisito de exposición del personaje.
        System.out.println("Verificación: producidos=" + total + "; comidos=" + caja.comidos);
        System.out.println("FIN: chefs terminados y bombonera vacía");
    }
}
