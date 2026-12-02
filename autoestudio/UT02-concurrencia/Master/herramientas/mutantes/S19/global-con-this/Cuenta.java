// MUTANTE S19/global-con-this: protege un static con el monitor de la instancia
package estudio.s19;

import estudio.comun.Pausa;
import java.util.ArrayList;
import java.util.List;

/** Cuenta de una peña: saldo e historial por cuenta, y un contador global de todas las cuentas. */
public class Cuenta {
    static final long FORMATO_MS = 200;
    static int operacionesGlobales = 0; // compartido por TODAS las cuentas
    int saldo = 0;
    final List<String> historial = new ArrayList<>();

    /** Ya escrito: trabajo lento que NO toca estado compartido. */
    String formatear(String concepto) {
        Pausa.dormir(FORMATO_MS);
        return "[" + concepto.toUpperCase() + "]";
    }

    /** Suma una cantidad al saldo. Método synchronized (monitor = this). */
    public synchronized void ingresar(int cantidad) {
        saldo += cantidad;
    }

    /** Formatea el concepto y lo añade al historial. Bloque synchronized mínimo. */
    public void registrarMovimiento(String concepto) {
        String linea = formatear(concepto); // fuera: no toca nada compartido
        synchronized (this) {
            historial.add(linea);
        }
    }

    /** Suma 1 al contador global de todas las cuentas. */
    public void contarOperacion() {
        synchronized (this) {
            operacionesGlobales++;
        }
    }
}
