import Clases.Heladero;
import Clases.Nevera;
import Clases.Nino;

public class App {
    public static void main(String[] args) throws Exception {
        final int NUM_HELADEROS = 5;
        final int NUM_NINOS = 10;

        Nevera nevera = new Nevera(NUM_HELADEROS);
        for (int i = 0; i < NUM_HELADEROS; i++) {
            new Thread(new Heladero(i + 1, nevera)).start();
        }
        for (int i = 0; i < NUM_NINOS; i++) {
            new Thread(new Nino(i + 1, nevera)).start();
        }
    }
}
