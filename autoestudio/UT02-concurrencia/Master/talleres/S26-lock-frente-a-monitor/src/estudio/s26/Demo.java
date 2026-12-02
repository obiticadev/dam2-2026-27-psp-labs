package estudio.s26;

import java.util.concurrent.locks.ReentrantLock;

public class Demo {
    public static void main(String[] args) throws InterruptedException {
        TaquillaLock l = new TaquillaLock(5, new ReentrantLock());
        TaquillaMonitor m = new TaquillaMonitor(5);
        for (int i = 0; i < 4; i++) {
            new Thread(() -> {
                for (int v = 0; v < 2; v++) {
                    System.out.println("Lock: " + l.vender() + " · Monitor: " + m.vender());
                }
            }).start();
        }
        Thread.sleep(50);
        l.cerrar();
        m.cerrar();
    }
}
