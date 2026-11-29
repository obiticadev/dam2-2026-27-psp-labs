/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package helado;

/**
 *
 * @author Usuario
 */
public class Helado {

    public enum sabores {
        Naranja, Limon, Almendra, Nata, Chocolate
    };
    double precio;
    String sabor;

    /**
     * @param args the command line arguments
     */
    public Helado() {
        this.precio = Math.random() * 2.55 + 0.45;
        this.sabor = sabores.values()[(int) (Math.random() * 3)].toString();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    @Override
    public String toString() {
        return "Helado{" + "precio=" + precio + ", sabor=" + sabor + '}';
    }
    
    
    
    
    
    
    
    
    
    

}
