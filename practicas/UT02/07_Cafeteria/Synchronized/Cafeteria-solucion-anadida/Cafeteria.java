import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

/** Solución añadida V1; no implementa el administrador de la V2 histórica. */
public class Cafeteria {
    static class Local {
        final int iniciales, clientes;
        final ArrayDeque<Integer> bandeja = new ArrayDeque<>();
        int preparados, entregados, pendientes, recaudacion, precioEntregado, maximo;
        Local(int b, int n) { iniciales = b; clientes = n; pendientes = n; }

        synchronized boolean preparar(int objetivo) throws InterruptedException {
            while (bandeja.size() == 50 && preparados < objetivo) wait();
            if (preparados == objetivo) return false;
            int[] precios = {150, 100, 80};
            bandeja.addLast(precios[preparados % 3]);
            preparados++;
            maximo = Math.max(maximo, bandeja.size());
            notifyAll();
            return true;
        }

        synchronized int coger() throws InterruptedException {
            while (bandeja.isEmpty()) wait();
            int precio = bandeja.removeFirst();
            precioEntregado += precio;
            entregados++;
            notifyAll();
            return precio;
        }

        synchronized void pagar(int precio) { recaudacion += precio; }
        synchronized void salir() { pendientes--; notifyAll(); }
        synchronized void esperarCierre() throws InterruptedException {
            while (pendientes > 0) wait();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Random azar = new Random(args.length > 0 ? Long.parseLong(args[0]) : 27);
        int b = 5 + azar.nextInt(46), n = 10 + azar.nextInt(61);
        Local local = new Local(b, n);
        CountDownLatch apertura = new CountDownLatch(2);
        List<Thread> camareras = new ArrayList<>(), clientes = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            camareras.add(new Thread(() -> {
                try {
                    while (local.preparar(b)) { /* Preparación antes de abrir. */ }
                    apertura.countDown();
                    apertura.await(); // Ambas han terminado la fase inicial.
                    while (local.preparar(Math.max(b, n))) { }
                    local.esperarCierre();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }, "Camarera-" + i));
        }
        for (Thread hilo : camareras) hilo.start();
        apertura.await(); // La puerta no se abre hasta tener B bocadillos.
        CountDownLatch puerta = new CountDownLatch(1);
        for (int i = 0; i < n; i++) {
            clientes.add(new Thread(() -> {
                try {
                    puerta.await();
                    Thread.sleep(5);
                    int precio = local.coger();
                    Thread.sleep(5);
                    local.pagar(precio);
                    Thread.sleep(5);
                    local.salir();
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }));
        }
        for (Thread hilo : clientes) hilo.start();
        puerta.countDown();
        for (Thread hilo : clientes) hilo.join();
        for (Thread hilo : camareras) hilo.join();
        if (local.entregados != n || local.pendientes != 0 || local.maximo > 50
                || local.preparados != Math.max(b, n)
                || local.recaudacion != local.precioEntregado
                || local.bandeja.size() != Math.max(0, b - n)) throw new AssertionError("Balance");
        System.out.println("B=" + b + "; N=" + n + "; vendidos=" + local.entregados);
        System.out.println("Caja=" + local.recaudacion + " céntimos; sobrantes=" + local.bandeja.size());
        System.out.println("FIN: todos los clientes han pagado y salido");
    }
}
