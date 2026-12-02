package estudio.s22;

/** 2 productores (5 piezas cada uno) y 3 empaquetadores que terminan solos. */
public class Demo {
    public static void main(String[] args) {
        Cinta cinta = new Cinta(2);
        for (int p = 0; p < 2; p++) {
            int base = p * 100;
            new Thread(() -> {
                for (int i = 1; i <= 5; i++) {
                    cinta.meter(new Pieza(base + i));
                }
                cinta.productorTermina();
            }).start();
        }
        for (int c = 1; c <= 3; c++) {
            int id = c;
            new Thread(() -> {
                try {
                    Pieza p = cinta.sacar();
                    while (p != Cinta.FIN) {
                        System.out.println("Empaquetador " + id + " empaqueta " + p);
                        p = cinta.sacar();
                    }
                    System.out.println("Empaquetador " + id + " termina");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}
