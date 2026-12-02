package estudio.s05;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** 6 coches, 2 plazas: cada coche aparca 1 segundo. */
public class Demo {
    public static void main(String[] args) {
        Aparcamiento ap = new Aparcamiento(2, new Semaphore(2));
        for (int i = 1; i <= 6; i++) {
            int id = i;
            new Thread(() -> {
                ap.entrar();
                System.out.println("Coche " + id + " aparca. Libres: " + ap.plazasLibres());
                Pausa.dormir(1000);
                ap.salir();
                System.out.println("Coche " + id + " sale");
            }).start();
        }
    }
}
