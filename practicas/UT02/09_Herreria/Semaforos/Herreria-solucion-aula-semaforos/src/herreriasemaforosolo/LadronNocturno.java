/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

import herreriasemaforosolo.Guardia;
import java.util.Stack;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class LadronNocturno extends Thread {

    private static Stack<Arma> cofreLadronOsado = new Stack<Arma>();

    @Override
    public void run() {
        try {
            Guardia.semaforoGuardia.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
        }
        while (Guardia.esDormido) {
            Guardia.semaforoGuardia.release();

            try {
                Ciclo.semaforoDia.acquire();
            } catch (InterruptedException ex) {
                Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
            }
            try {
                Guardia.semaforoGuardia.acquire();
            } catch (InterruptedException ex) {
                Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
            }
            while (!Ciclo.esDia && Guardia.esDormido) {
                Guardia.semaforoGuardia.release();
                Ciclo.semaforoDia.release();
                cofreLadronOsado.addAll(Herreria.retirarTodasArmas());
                try {
                    Ciclo.semaforoDia.acquire();
                } catch (InterruptedException ex) {
                    Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
                }
                try {
                    Guardia.semaforoGuardia.acquire();
                } catch (InterruptedException ex) {
                    Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            Guardia.semaforoGuardia.release();
            Ciclo.semaforoDia.release();

            try {
                Guardia.semaforoGuardia.acquire();
            } catch (InterruptedException ex) {
                Logger.getLogger(LadronNocturno.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        Guardia.semaforoGuardia.release();

        System.out.println("Soy ladron cauto y me han pillado!!");
        
        Object Guardia = null;

              
    }

    public   static Stack<Arma> getCofreLadronOsado() {
        return cofreLadronOsado;
    }

}
