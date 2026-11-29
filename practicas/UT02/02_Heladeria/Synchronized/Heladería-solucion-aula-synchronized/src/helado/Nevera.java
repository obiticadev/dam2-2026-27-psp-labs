/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helado;

import java.util.Stack;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Nevera {

    final int MAX_CAPACIDAD = 25;
    Stack<Helado> nevera;
    //ReentrantLock lock;

    public Nevera() {
        this.nevera = new Stack<Helado>();
        //   this.lock = new ReentrantLock();

    }

    public synchronized boolean meterHelado(Helado helado) {

        while (nevera.size() >= MAX_CAPACIDAD) {
            try {
                wait();
            } catch (InterruptedException ex) {
                Logger.getLogger(Nevera.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        //   boolean resultado = false;
        //  lock.lock();
        // if (nevera.size() < MAX_CAPACIDAD) {
        nevera.push(helado);
        System.out.println("SOy el heladero y he metido el helado " + helado.toString());
        notifyAll();
        //    resultado = true;
        //  }
        //  lock.unlock();
        return true;

    }

    public synchronized Helado sacarHelado() {

        while (nevera.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException ex) {
                Logger.getLogger(Nevera.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        Helado h = null;
        //    lock.lock();
        //      if (nevera.size() > 0) {
        h = nevera.pop();
        notifyAll();
        System.out.println("SOy el niño y he sacado el helado " + h.toString());

        //  }
        //     lock.unlock();
        return h;
    }

}
