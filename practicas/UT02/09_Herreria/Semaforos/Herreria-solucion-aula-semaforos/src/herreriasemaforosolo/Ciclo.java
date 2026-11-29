/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class Ciclo extends Thread {

    public static boolean esDia = true;
    static Semaphore semaforoDia= new Semaphore(4);
    
  

    @Override
    public void run() {

        for (int i = 0; i < 3; i++) {

            try {

                System.out.println("Inicio del dia");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ex) {
                    Logger.getLogger(Ciclo.class.getName()).log(Level.SEVERE, null, ex);
                }
                semaforoDia.acquire(4);
                esDia = !esDia;
                semaforoDia.release(4);
                
                System.out.println("Se hace de noche");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ex) {
                    Logger.getLogger(Ciclo.class.getName()).log(Level.SEVERE, null, ex);
                }
                semaforoDia.acquire(4);
                esDia = !esDia;
                semaforoDia.release(4);
                
            } catch (InterruptedException ex) {
                Logger.getLogger(Ciclo.class.getName()).log(Level.SEVERE, null, ex);
            }

        }

        System.out.println("EL DIA HA ACABADO ARRIBA LAS ARMAS!!!");

    }

}
