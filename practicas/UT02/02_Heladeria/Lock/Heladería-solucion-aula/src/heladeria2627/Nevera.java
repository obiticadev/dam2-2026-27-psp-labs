/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package heladeria2627;

import java.util.Stack;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 * @author Usuario
 */
public class Nevera {

    static Stack<Helado> nevera = new Stack<Helado>();
    static ReentrantLock lockNevera = new ReentrantLock();
    static final int MAX = 25;

    public Nevera() {
    }

    public static boolean meterHelado(Helado h) {
        //intento
        boolean esMetido = false;
        lockNevera.lock();
        if (nevera.size() < 25) {
            nevera.push(h);
            esMetido = true;
            System.out.println("Soy el heladero y he metido :"+h.toString());
        }
        lockNevera.unlock();
        return esMetido;
    }

    public static Helado sacarHelado() {
        Helado heladoaux=null;
          lockNevera.lock();
          if(nevera.size()>0){
          heladoaux=nevera.pop();
           System.out.println("Soy el niño y he sacado :"+heladoaux.toString());
          }
          lockNevera.unlock();
         return heladoaux; 
          
    }

}
