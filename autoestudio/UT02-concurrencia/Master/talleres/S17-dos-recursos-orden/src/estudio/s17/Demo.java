package estudio.s17;

import java.util.concurrent.Semaphore;

public class Demo {
    public static void main(String[] args) {
        Alquiler a = new Alquiler(2, 3, new Semaphore(1), new Semaphore(1));
        for (int i = 1; i <= 4; i++) {
            int id = i;
            new Thread(() -> {
                ResultadoEquipo r = a.obtenerEquipo();
                System.out.println("Cliente " + id + ": " + r);
                if (r == ResultadoEquipo.EQUIPO) {
                    a.devolverEquipo();
                }
            }).start();
        }
    }
}
