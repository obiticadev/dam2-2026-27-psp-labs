package estudio.s24;

import java.util.concurrent.locks.ReentrantLock;

public class Demo {
    public static void main(String[] args) {
        Impresora imp = new Impresora(new ReentrantLock());
        for (int i = 1; i <= 4; i++) {
            int id = i;
            new Thread(() -> System.out.println("Oficinista " + id + " imprime: " + imp.imprimirConReintento(id, 6))).start();
        }
    }
}
