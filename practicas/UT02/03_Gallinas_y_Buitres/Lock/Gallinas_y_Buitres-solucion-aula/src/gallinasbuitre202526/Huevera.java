/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gallinasbuitre202526;

import java.util.Stack;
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
    ReentrantLock lockHuevera;
    Granjero granjero;

    public Huevera(Stack<Huevo> huevera, ReentrantLock lockHuevera, Granjero granjero) {
        this.huevera = huevera;
        this.lockHuevera = lockHuevera;
        this.granjero = granjero;
    }

    public void meterHuevo(Huevo h) {
        lockHuevera.lock();
        granjero.lock.lock();
        while (huevera.size() >= CANTIDAD_MAX && granjero.esDormido) {
            lockHuevera.unlock();
            granjero.lock.unlock();
            try {
                //Esperar
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
            }
            lockHuevera.lock();
            granjero.lock.lock();
        }
        if (granjero.esDormido) {
            huevera.push(h);
            System.out.println("He metido el huevo " + h.toString());
        }
        lockHuevera.unlock();
        granjero.lock.unlock();

    }

    public Huevo sacarHuevo() {
        Huevo huevo = null;
        lockHuevera.lock();
        granjero.lock.lock();
        while (huevera.empty()&& granjero.esDormido) {
            lockHuevera.unlock();
            granjero.lock.unlock();
            try {
                //Esperar
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                Logger.getLogger(Huevera.class.getName()).log(Level.SEVERE, null, ex);
            }
            lockHuevera.lock();
            granjero.lock.lock();
        }
        if (granjero.esDormido) {
            huevo = huevera.pop();
            System.out.println("He sacado el huevo " + huevo.toString());
        }
        lockHuevera.unlock();
        granjero.lock.unlock();
        return huevo;

    }

}
