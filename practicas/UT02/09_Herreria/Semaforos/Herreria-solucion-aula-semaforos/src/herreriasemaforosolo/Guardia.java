/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

import java.util.Stack;
import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class Guardia extends Thread {

    public static boolean esDormido = true;
     public static final int MAXLECTURAGUARDIA=4;
    public static Semaphore semaforoGuardia= new Semaphore(MAXLECTURAGUARDIA);
  

    @Override
    public void run() {
        try {
            int valorTotalDiurno = 0;
            int valorTotalNocturno = 0;
            try {
                Thread.sleep(30000);
            } catch (InterruptedException ex) {
                Logger.getLogger(Ciclo.class.getName()).log(Level.SEVERE, null, ex);
            }
            semaforoGuardia.acquire(MAXLECTURAGUARDIA);
            esDormido=false;
            semaforoGuardia.release(MAXLECTURAGUARDIA);
            System.out.println("Hora de cazar a los ladrones");
            
            Stack<Arma> cofreDiurno = LadronDiurno.getCofreLadronCauto();
            Stack<Arma> cofreNocturno = LadronNocturno.getCofreLadronOsado();
            
            for (Arma arma : cofreDiurno) {
                valorTotalDiurno += arma.getPrecio();
            }
            for (Arma arma : cofreNocturno) {
                valorTotalNocturno += arma.getPrecio();
            }
            
            if (valorTotalDiurno > 50) {
                System.out.println("El ladron osado tiene un valor total robado de" + valorTotalDiurno + "Ejecutado");
            } else {
                System.out.println("El ladron osado tiene un valor total robado de" + valorTotalDiurno + "multa y exiliado");
            }
           
            if (valorTotalNocturno > 50) {
                System.out.println("El ladron cauto tiene un valor total robado de" + valorTotalDiurno + "Ejecutado");
            } else {
                System.out.println("El ladron cauto tiene un valor total robado de" + valorTotalDiurno + "multa y exiliado");
            }
            
            
            Herreria.devolverTodas(cofreDiurno);
            
            Herreria.devolverTodas(cofreNocturno);
            
        } catch (InterruptedException ex) {
            Logger.getLogger(Guardia.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }

}
