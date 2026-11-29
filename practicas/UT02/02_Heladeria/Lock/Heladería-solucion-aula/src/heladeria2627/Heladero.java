/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package heladeria2627;

import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Heladero implements Runnable {

    int identificador;
    int cantidadHelados;
    
    
    static int heladerosVivos=5;
    public static ReentrantLock lockHeladero= new ReentrantLock();
    
    public Heladero(int identificador) {
        this.identificador = identificador;
        cantidadHelados = (int) (Math.random() * 25 + 25);
    }

    @Override
    public void run() {
        // throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        System.out.println("Soy el heladero " + identificador);

        while (cantidadHelados > 0) {
            Helado h = new Helado();
            boolean esMetido = Nevera.meterHelado(h);
            if (esMetido) {
                cantidadHelados--;
                 h = new Helado();
                  try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Logger.getLogger(Niño.class.getName()).log(Level.SEVERE, null, ex);
            }
            }
           

        }
        lockHeladero.lock();
        heladerosVivos--;
        System.err.println("Soy el heladero "+identificador+" y me voy");
        lockHeladero.unlock();
    }

}
