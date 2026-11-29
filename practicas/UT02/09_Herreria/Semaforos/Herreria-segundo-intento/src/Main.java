import Clases.Ciclo;
import Clases.Guardia;
import Clases.Herreria;
import Clases.Herrero;
import Clases.LadronDia;
import Clases.LadronNoche;

public class Main {
    public static void main(String[] args) throws Exception {
        Ciclo ciclo = new Ciclo();
        Herreria herreria = new Herreria(ciclo);
        Guardia guardia = new Guardia(ciclo);
        new Thread(ciclo).start();
        new Thread(guardia).start();

        for (int i = 0; i < 2; i++) {
            Herrero herrero = new Herrero(i + 1, herreria, ciclo);
            new Thread(herrero).start();
        }

        new Thread(new LadronDia(herreria)).start();
        new Thread(new LadronNoche(herreria)).start();
    }
}
