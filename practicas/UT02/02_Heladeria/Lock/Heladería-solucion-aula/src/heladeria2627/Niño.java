/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package heladeria2627;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Niño implements Runnable {

    int identificador;

    public Niño(int identificador) {
        this.identificador = identificador;
    }

    @Override
    public void run() {
        // throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        System.out.println("Soy el niño " + identificador);
        Nevera.lockNevera.lock();
        Heladero.lockHeladero.lock();
        while (Heladero.heladerosVivos!=0 || !Nevera.nevera.isEmpty()) {
             Nevera.lockNevera.unlock();
             Heladero.lockHeladero.unlock();
            Helado h = Nevera.sacarHelado();
            if (h != null) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Logger.getLogger(Niño.class.getName()).log(Level.SEVERE, null, ex);
                }//Nevera.lockNevera.lock();?¿
                System.out.println("Soy niño " + identificador + " y me comi " + h.toString());
            }
             Nevera.lockNevera.lock();
             Heladero.lockHeladero.lock();
        }
        Nevera.lockNevera.unlock();
        Heladero.lockHeladero.unlock();
       // System.err.println("Soy el niño y me voy");

    }

}
