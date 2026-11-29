/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

import java.util.Stack;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class LadronDiurno extends Thread {

    private static Stack<Arma> cofreLadronCauto = new Stack<Arma>();

    @Override
    public void run() {
        try {
            Guardia.semaforoGuardia.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(LadronDiurno.class.getName()).log(Level.SEVERE, null, ex);
        }
        while (Guardia.esDormido) {
            try {
                Guardia.semaforoGuardia.release();

                Ciclo.semaforoDia.acquire();
                Guardia.semaforoGuardia.acquire();
                while (Ciclo.esDia && Guardia.esDormido) {
                    try {
                        Ciclo.semaforoDia.release();
                        Guardia.semaforoGuardia.release();
                        Arma arma = Herreria.retirarAmra();
                        if (arma != null) {
                            cofreLadronCauto.add(arma);
                            esperarAleatorio();
                        }
                        Ciclo.semaforoDia.acquire();
                        Guardia.semaforoGuardia.acquire();
                    } catch (InterruptedException ex) {
                        Logger.getLogger(LadronDiurno.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
                Ciclo.semaforoDia.release();
                Guardia.semaforoGuardia.release();

                try {
                    Guardia.semaforoGuardia.acquire();
                } catch (InterruptedException ex) {
                    Logger.getLogger(LadronDiurno.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (InterruptedException ex) {
                Logger.getLogger(LadronDiurno.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        Guardia.semaforoGuardia.release();
        System.out.println("Soy ladron osado y me han pillado!!");

    }

    public void esperarAleatorio() {
        int tiempo = (int) (Math.random() * 700 + 100);
        try {
            Thread.sleep(tiempo);
        } catch (InterruptedException ex) {
            Logger.getLogger(Herrero.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public static Stack<Arma> getCofreLadronCauto() {
        return cofreLadronCauto;
    }

}
