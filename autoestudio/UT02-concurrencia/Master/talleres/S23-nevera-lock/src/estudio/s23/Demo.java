package estudio.s23;

import java.util.concurrent.locks.ReentrantLock;

/** Un heladero mete 6 helados (el de pistacho lo rechaza el inspector); un niño saca. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Inspector inspector = h -> {
            if (h.sabor.equals("pistacho")) {
                throw new IllegalStateException("pistacho caducado");
            }
        };
        Nevera nevera = new Nevera(3, new ReentrantLock(), inspector);
        String[] sabores = {"fresa", "limón", "pistacho", "nata", "café", "vainilla"};
        Thread heladero = new Thread(() -> {
            for (String s : sabores) {
                try {
                    while (!nevera.meter(new Helado(s))) {
                        Thread.sleep(50); // llena: reintentar sin el cerrojo
                    }
                    System.out.println("Guardado " + s);
                } catch (IllegalStateException e) {
                    System.out.println("Rechazado: " + e.getMessage());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        heladero.start();
        heladero.join();
        Helado h = nevera.sacar();
        while (h != null) {
            System.out.println("El niño come " + h);
            h = nevera.sacar();
        }
    }
}
