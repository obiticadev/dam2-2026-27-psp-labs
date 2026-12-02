package estudio.s06;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Restaurante de 6 sillas; grupos de 4, 3, 2 y 5. */
public class Demo {
    public static void main(String[] args) {
        Restaurante r = new Restaurante(6, new Semaphore(6));
        int[] grupos = { 4, 3, 2, 5 };
        for (int g : grupos) {
            new Thread(() -> {
                r.reservarMesa(g);
                System.out.println("Se sienta un grupo de " + g);
                Pausa.dormir(800);
                r.liberarMesa(g);
                System.out.println("Se va el grupo de " + g);
            }).start();
        }
    }
}
