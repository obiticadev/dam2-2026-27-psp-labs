package estudio.s13;

import java.util.concurrent.Semaphore;

/** Dos cocineros cogen a la vez con N = 2. Con la versión sin reparar, ¿terminan? */
public class Demo {
    public static void main(String[] args) {
        Despensa d = new Despensa(5, new Semaphore(2), 2);
        for (int i = 1; i <= 2; i++) {
            int id = i;
            new Thread(() -> {
                for (int v = 0; v < 3; v++) {
                    System.out.println("Cocinero " + id + ": " + d.cogerConReintento());
                }
            }).start();
        }
    }
}
