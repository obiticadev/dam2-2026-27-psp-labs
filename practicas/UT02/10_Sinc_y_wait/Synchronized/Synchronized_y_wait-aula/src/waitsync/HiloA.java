/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package waitsync;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author aleja
 */
public class HiloA extends Thread {

    private Almacen almacen;

    public HiloA(Almacen almacen) {
        this.almacen = almacen;
    }
    
    
    @Override
    public void run() {
        int i=0;
        while (true) {
            
            try {
                almacen.añadir(i+"");
               
            } catch (InterruptedException ex) {
                Logger.getLogger(HiloA.class.getName()).log(Level.SEVERE, null, ex);
            }
            i++;
            
            
        }

    }

}
