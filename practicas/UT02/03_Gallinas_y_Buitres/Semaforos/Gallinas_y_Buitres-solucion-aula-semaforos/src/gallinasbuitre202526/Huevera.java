/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gallinasbuitre202526;

import java.util.Stack;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Huevera {

    final int CANTIDAD_MAX = 12;
    Stack<Huevo> huevera;
    // ReentrantLock lockHuevera;
    Semaphore semaforoHuevera;
    Granjero granjero;

    public Huevera(Stack<Huevo> huevera, Semaphore semaforoHuevera, Granjero granjero) {
        this.huevera = huevera;
        this.semaforoHuevera = semaforoHuevera;
        //this.lockHuevera = lockHuevera;
        this.granjero = granjero;
    }

    public void meterHuevo(Huevo h) {
        boolean esMetido=false;
   //     do{
        try {
            //   lockHuevera.lock();
            //    granjero.lock.lock();

            semaforoHuevera.acquire();
            granjero.semaforoGranjero.acquire();
            while (huevera.size() >= CANTIDAD_MAX && granjero.esDormido) {
                try {
                    //   lockHuevera.unlock();
                    //  granjero.lock.unlock();

                    semaforoHuevera.release();
                    granjero.semaforoGranjero.release();
                    try {
                        //Esperar
                        Thread.sleep(100);
                    } catch (InterruptedException ex) {
                        //Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
                        System.err.println("fallo!!");
                    }
                    //    lockHuevera.lock();
                    //    granjero.lock.lock();
                    semaforoHuevera.acquire();
                    granjero.semaforoGranjero.acquire();
                } catch (InterruptedException ex) {
                    Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            if (granjero.esDormido && semaforoHuevera.tryAcquire(19)) {
                huevera.push(h);
                esMetido=true;
                System.out.println("He metido el huevo " + h.toString());
                semaforoHuevera.release(19);
            }
            //  lockHuevera.unlock();
            // granjero.lock.unlock();
            semaforoHuevera.release();
            granjero.semaforoGranjero.release();
        } catch (InterruptedException ex) {
            Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
        }

        
        
        
     //   }while(!esMetido);
        
   
     
        
    }

    public Huevo sacarHuevo() {
        Huevo huevo = null;
        try {
            //     lockHuevera.lock();
            //    granjero.lock.lock();
            semaforoHuevera.acquire();
            granjero.semaforoGranjero.acquire();
            while (huevera.empty() && granjero.esDormido) {
                try {
                    // lockHuevera.unlock();
                    //  granjero.lock.unlock();
                    semaforoHuevera.release();
                    granjero.semaforoGranjero.release();

                    try {
                        //Esperar
                        Thread.sleep(100);
                    } catch (InterruptedException ex) {
                        Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
                    }

                    //   lockHuevera.lock();
                    //  granjero.lock.lock();
                    semaforoHuevera.acquire();
                    granjero.semaforoGranjero.acquire();
                } catch (InterruptedException ex) {
                    Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            if (granjero.esDormido && semaforoHuevera.tryAcquire(19)) {
                huevo = huevera.pop();
                System.out.println("He sacado el huevo " + huevo.toString());
                semaforoHuevera.release(19);
            }
            // lockHuevera.unlock();
            //  granjero.lock.unlock();
            semaforoHuevera.release();
            granjero.semaforoGranjero.release();

        } catch (InterruptedException ex) {
            Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
        }
        return huevo;
    }

}
