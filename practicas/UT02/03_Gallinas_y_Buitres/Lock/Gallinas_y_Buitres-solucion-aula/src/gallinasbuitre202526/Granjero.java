/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gallinasbuitre202526;

import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Granjero extends Thread {

    boolean esDormido = true;
    ReentrantLock lock;

    public Granjero() {
        this.lock = new ReentrantLock();
    }

    @Override
    public void run() {

        try {
            Thread.sleep(7000);
        } catch (InterruptedException ex) {
            Logger.getLogger(Granjero.class.getName()).log(Level.SEVERE, null, ex);
        }
        lock.lock();
        System.err.println("SOY EL GRANJERO TODO EL MUNDO FUERA");
        esDormido = false;
        lock.unlock();

    }

}
