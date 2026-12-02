package estudio.s03;

import java.util.concurrent.Semaphore;

/** Seis vendedoras intentan vender 2 entradas cada una; solo hay 10. */
public class Demo {
    public static void main(String[] args) {
        Taquilla taquilla = new Taquilla(10, new Semaphore(1));
        for (int i = 1; i <= 6; i++) {
            int id = i;
            new Thread(() -> {
                for (int j = 0; j < 2; j++) {
                    System.out.println("Vendedora " + id + ": " + taquilla.venderEntrada());
                }
            }).start();
        }
    }
}
