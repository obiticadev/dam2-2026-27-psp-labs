import Clases.Cliente;
import Clases.Mostrador;
import Clases.Nevera;
import Clases.Pizzero;
import Clases.Repartidor;

public class Main {
    public static void main(String[] args) throws Exception {
        final int PIZZEROS = 5;
        final int CLIENTES = 10;

        Nevera nevera = new Nevera();
        Mostrador mostrador = new Mostrador(nevera);
        Repartidor repartidor = new Repartidor(nevera, mostrador);

        repartidor.cargarCamion();
        repartidor.repartirEn(nevera);

        Thread hiloRepartidor = new Thread(repartidor);
        hiloRepartidor.start();

        for (int i = 0; i < PIZZEROS; i++) {
            Pizzero pizzero = new Pizzero(i + 1, nevera, mostrador);
            new Thread(pizzero).start();
        }

        for (int i = 0; i < CLIENTES; i++) {
            Cliente cliente = new Cliente(i + 1, mostrador);
            new Thread(cliente).start();
        }

        /*
         * 5 pizzeros
         * 1 repartidor llena el frigorífico de ingredientes por la mañana
         * 500 ingredientes como máximo caben en el frogorífico
         * 10 clientes (si es posible consumirán una pizza)
         * 
         * cada pizzero recoge de 1 en 1 los ingredientes hasta 5 para una pizza
         * las sobras finales tambien se juntan en una pizza
         * 
         * en 30s el repartidor retira todos los ingredientes en su camión (max500)
         */

    }
}
