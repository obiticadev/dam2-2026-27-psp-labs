package estudio.s09;

import java.util.concurrent.Semaphore;

/** 6 clientes, 2 cabinas: observa quién entra a la primera y quién reintenta. */
public class Demo {
    public static void main(String[] args) {
        Probador probador = new Probador(new Semaphore(2));
        for (int i = 1; i <= 6; i++) {
            int id = i;
            new Thread(() -> System.out.println("Cliente " + id + " se ha probado: "
                    + probador.probarseConReintentos(5))).start();
        }
    }
}
