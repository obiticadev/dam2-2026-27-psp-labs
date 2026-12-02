package estudio.s21;

/** 2 cocineros (5 platos cada uno) y 2 camareros (5 platos cada uno), bandeja de 2. */
public class Demo {
    public static void main(String[] args) {
        Bandeja bandeja = new Bandeja(2);
        for (int c = 1; c <= 2; c++) {
            int id = c;
            new Thread(() -> {
                try {
                    for (int i = 1; i <= 5; i++) {
                        bandeja.meter("plato " + id + "." + i);
                        System.out.println("Cocinero " + id + " mete plato " + id + "." + i);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
            new Thread(() -> {
                try {
                    for (int i = 1; i <= 5; i++) {
                        System.out.println("Camarero " + id + " saca " + bandeja.sacar());
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}
