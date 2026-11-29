/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sync;

/**
 *
 * @author aleja
 */
public class ClaseB implements Runnable{

   
    
    
    @Override
    public void run() {
      
       synchronized(ClaseA.class){
            
            ClaseA.valor--;
            System.out.println("valor "+ClaseA.valor);
        
      }
        
        
        
    }
    
}
