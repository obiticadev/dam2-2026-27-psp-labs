/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gallinasbuitre202526;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Granjero extends Thread {

    boolean esDormido = true;
   // ReentrantLock lock;
Semaphore semaforoGranjero;
    public Granjero() {
        //this.lock = new ReentrantLock();
        this.semaforoGranjero= new Semaphore(20);
    }

    @Override
    public void run() {

 

            try {
                Thread.sleep(7000);
            } catch (InterruptedException ex) {
                Logger.getLogger(Granjero.class.getName()).log(Level.SEVERE, null, ex);
            }
                   try {
            // lock.lock();
            semaforoGranjero.acquire(20);
            System.err.println("SOY EL GRANJERO TODO EL MUNDO FUERA");
            esDormido = false;
            semaforoGranjero.release(20);
            //  lock.unlock();
            
        } catch (InterruptedException ex) {
            Logger.getLogger(Granjero.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}
