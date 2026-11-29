/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

import herreriasemaforosolo.Guardia;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class Herrero extends Thread {

    @Override
    public void run() {
        Arma arma = new Arma();
        esperarAleatorio();

        try {
            Guardia.semaforoGuardia.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(Herrero.class.getName()).log(Level.SEVERE, null, ex);
        }
        while (Guardia.esDormido) {
            try {
                Guardia.semaforoGuardia.release();
                
                
                
                
                Ciclo.semaforoDia.acquire();
                Guardia.semaforoGuardia.acquire();
                while (Ciclo.esDia && Guardia.esDormido) {
                    Ciclo.semaforoDia.release();
                    Guardia.semaforoGuardia.release();
                    if (Herreria.meterArma(arma)) {
                        arma = new Arma();
                        esperarAleatorio();
                    }
                    Ciclo.semaforoDia.acquire();
                    Guardia.semaforoGuardia.acquire();
                }
                Ciclo.semaforoDia.release();
                Guardia.semaforoGuardia.release();
                Guardia.semaforoGuardia.acquire();
            } catch (InterruptedException ex) {
                Logger.getLogger(Herrero.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        Guardia.semaforoGuardia.release();
        System.out.println("Los herreros se van");
    }

    public void esperarAleatorio() {
        int tiempo = (int) (Math.random() * 200 + 100);
        try {
            Thread.sleep(tiempo);
        } catch (InterruptedException ex) {
            Logger.getLogger(Herrero.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}
