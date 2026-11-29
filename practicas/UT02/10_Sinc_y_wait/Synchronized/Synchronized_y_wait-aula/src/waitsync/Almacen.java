/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package waitsync;

import java.util.Stack;

/**
 *
 * @author aleja
 */
public class Almacen {

    public static Stack<String> pila = new Stack<String>();

    public synchronized void añadir(String mensaje) throws InterruptedException {

        if (!pila.isEmpty()) {
            wait();
            pila.push(mensaje);

        } else {
            pila.push(mensaje);

        }
        System.out.println("Soy hilo A y he metido :" + mensaje);
        notify();
    }

    public synchronized String sacar() throws InterruptedException {
        String mensaje = "";
        if (pila.isEmpty()) {
            wait();
            mensaje = pila.pop();

        } else {
            mensaje = pila.pop();

        }
        System.out.println("Soy hilo B y he sacado :" + mensaje);
        notify();
        return mensaje;

    }

}
