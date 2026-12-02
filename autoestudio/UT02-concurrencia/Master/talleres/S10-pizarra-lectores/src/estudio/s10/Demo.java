package estudio.s10;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** 4 animales leen la fase sin parar; el reloj la cambia 3 veces. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 5;
        Pizarra p = new Pizarra(new Semaphore(n), n);
        for (int i = 1; i <= 4; i++) {
            int id = i;
            new Thread(() -> {
                Fase f = p.leerFase();
                while (f != Fase.NOCHE) {
                    Pausa.dormir(200);
                    f = p.leerFase();
                }
                System.out.println("Animal " + id + " se duerme");
            }).start();
        }
        Pausa.dormir(500);
        p.cambiarFase(Fase.TARDE);
        System.out.println("Reloj: tarde");
        Pausa.dormir(500);
        p.cambiarFase(Fase.NOCHE);
        System.out.println("Reloj: noche");
    }
}
