/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package heladeria2627;



/**
 *
 * @author aleja
 */
public class Helado {
    double precio;
    String sabor;
    public enum sabores {Naranja,Limon,Almendra,Nata,Chocolate};

    public Helado() {
    this.precio= Math.random()*2.55+0.45;
    this.sabor= sabores.values()[(int) (Math.random()*3)].toString();
    }

    public Helado(double precio, String sabor) {
        this.precio = precio;
        this.sabor = sabor;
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
