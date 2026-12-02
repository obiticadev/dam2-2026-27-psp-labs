package estudio.s15;

import java.util.concurrent.Semaphore;

public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 8;
        Biblioteca b = new Biblioteca(3, 2, new Semaphore(n), new Semaphore(n), new Semaphore(1), n);
        for (int i = 1; i <= 7; i++) {
            int id = i;
            new Thread(() -> System.out.println("Estudiante " + id + ": " + b.obtenerPortatil())).start();
        }
        Thread.sleep(800);
        b.cerrar();
        System.out.println("Biblioteca cerrada");
    }
}
