/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package waitsync;

/**
 *
 * @author aleja
 */
public class WaitSync {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        Almacen almacen = new Almacen();
        
        HiloA hA= new HiloA(almacen);
        Thread tA= new Thread(hA);
        tA.start();
        
         HiloB hB= new HiloB(almacen);
        Thread tB= new Thread(hB);
        tB.start();
        
    }
    
}
