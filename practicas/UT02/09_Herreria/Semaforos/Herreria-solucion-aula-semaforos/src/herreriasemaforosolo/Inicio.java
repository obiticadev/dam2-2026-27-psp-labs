/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

/**
 *
 * @author aleja
 */
public class Inicio {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here

        //Empieza el cicle
        Ciclo c = new Ciclo();
        Thread t = new Thread(c);
        t.start();
        //Los guardias duermen
        Guardia g = new Guardia();
        Thread t2 = new Thread(g);
        t2.start();
        //Los herreros empiezan 
        for (int i = 0; i < 2; i++) {

            Herrero h = new Herrero();
            Thread t3 = new Thread(h);
            t3.start();

        }
        //Ladrones empiezan
        LadronDiurno lC = new LadronDiurno();
        Thread t4 = new Thread(lC);
        t4.start();

        //Ladrones empiezan
        LadronNocturno lO = new LadronNocturno();
        Thread t5 = new Thread(lO);
        t5.start();

    }

}
