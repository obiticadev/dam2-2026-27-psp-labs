package estudio.s12;

import java.util.concurrent.Semaphore;

/** 6 mensajeros retiran de un almacén con 4 paquetes. */
public class Demo {
    public static void main(String[] args) {
        int n = 6;
        Almacen almacen = new Almacen(4, new Semaphore(n), n);
        for (int i = 1; i <= n; i++) {
            int id = i;
            new Thread(() -> System.out.println("Mensajero " + id + ": " + almacen.retirarConReintento())).start();
        }
    }
}
