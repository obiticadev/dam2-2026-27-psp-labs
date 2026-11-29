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
public class Herreria {

    private static Stack<Arma> cofre = new Stack<Arma>();
    private static Semaphore semaforoCofre = new Semaphore(3);
    private static final int MAXIMO = 20;

    public static boolean meterArma(Arma h) {

        boolean esMetido = false;
        try {
            semaforoCofre.acquire(1);
            Guardia.semaforoGuardia.acquire();
            Ciclo.semaforoDia.acquire();
            if (cofre.size() < 20 && semaforoCofre.tryAcquire(2) && Guardia.esDormido && Ciclo.esDia) {
                
                h = cofre.push(h);
                System.out.println("Soy el herrero  y he metido " + h.toString());
                semaforoCofre.release(2);
                esMetido = true;

            }

            Guardia.semaforoGuardia.release();
            Ciclo.semaforoDia.release();
            
        } catch (InterruptedException ex) {
            Logger.getLogger(Herreria.class.getName()).log(Level.SEVERE, null, ex);
        }
        //  System.out.println("Soy el HERRERO Y QUIERO PEDIR PERMISOS "+semaforoCofre.availablePermits());
        //  System.out.println("Soy el HERRERO Y QUIERO PEDIR PERMISOS "+semaforoCofre.availablePermits());
        semaforoCofre.release(1);
        return esMetido;
    }

    public static Arma retirarAmra() {
        Arma h = null;
        try {
            semaforoCofre.acquire(1);
            Guardia.semaforoGuardia.acquire();
            Ciclo.semaforoDia.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(Herreria.class.getName()).log(Level.SEVERE, null, ex);
        }
        if (!cofre.empty() && semaforoCofre.tryAcquire(2) && Guardia.esDormido && Ciclo.esDia) {
            h = cofre.pop();
            System.out.println("Soy el ladron osado y he sacado " + h.toString());
            semaforoCofre.release(2);
            
        }
        semaforoCofre.release(1);
        Guardia.semaforoGuardia.release();
        Ciclo.semaforoDia.release();
        return h;
    }

    public static Stack<Arma> retirarTodasArmas() {
        Stack<Arma> nuevoCofre = new Stack<Arma>();
        nuevoCofre = cofre;
        cofre = new Stack<Arma>();
        if (nuevoCofre.size() > 0) {
            System.out.println("Soy el ladron Cauto y he robado todas las armas por la noche, en total " + nuevoCofre.size());
        }
        return nuevoCofre;
    }

    public static void devolverTodas(Stack<Arma> cofreRobado) {
        while (cofre.size() < MAXIMO) {
            cofre.add(cofreRobado.pop());
        }
        System.out.println("Se devolvieron todas las armas (las que caben)");
    }

}
