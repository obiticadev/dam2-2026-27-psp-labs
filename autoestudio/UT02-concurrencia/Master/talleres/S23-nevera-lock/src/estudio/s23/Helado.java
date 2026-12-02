package estudio.s23;

/** Ya escrito. */
public class Helado {
    final String sabor;

    public Helado(String sabor) {
        this.sabor = sabor;
    }

    @Override
    public String toString() {
        return "helado de " + sabor;
    }
}
