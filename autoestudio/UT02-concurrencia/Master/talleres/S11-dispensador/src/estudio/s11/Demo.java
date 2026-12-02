package estudio.s11;

import java.util.concurrent.Semaphore;

/** 3 reponedores y 3 clientes (N = 6). Cuenta cuántas veces sale OCUPADO. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 6;
        Dispensador d = new Dispensador(4, 0, new Semaphore(n), n);
        int[] ocupados = new int[n];
        Thread[] hilos = new Thread[n];
        for (int i = 0; i < n; i++) {
            int id = i;
            boolean repone = i < 3;
            hilos[i] = new Thread(() -> {
                int hechos = 0;
                while (hechos < 20) {
                    ResultadoIntento r = repone ? d.meter() : d.sacar();
                    if (r == ResultadoIntento.HECHO) {
                        hechos++;
                    } else if (r == ResultadoIntento.OCUPADO) {
                        ocupados[id]++;
                    }
                    Thread.yield();
                }
            });
            hilos[i].start();
        }
        for (Thread h : hilos) {
            h.join();
        }
        int total = 0;
        for (int o : ocupados) {
            total += o;
        }
        System.out.println("Unidades al final: " + d.leerUnidades() + " · intentos OCUPADO: " + total);
    }
}
