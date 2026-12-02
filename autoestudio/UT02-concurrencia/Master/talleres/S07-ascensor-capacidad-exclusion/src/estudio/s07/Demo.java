package estudio.s07;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Ascensor de 3 personas; 6 vecinos suben, viajan y bajan. */
public class Demo {
    public static void main(String[] args) {
        Ascensor a = new Ascensor(new Semaphore(3), new Semaphore(1));
        for (int i = 1; i <= 6; i++) {
            String nombre = "vecino" + i;
            new Thread(() -> {
                a.subir(nombre);
                System.out.println(nombre + " sube. Dentro: " + a.quienesDentro());
                Pausa.dormir(700);
                a.bajar(nombre);
            }).start();
        }
    }
}
