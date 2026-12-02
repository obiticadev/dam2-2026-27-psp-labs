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
        // TODO S19: contrato en README.md (ya tiene synchronized en la firma).
        throw new UnsupportedOperationException("S19 ingresar pendiente");
    }

    /** Formatea el concepto y lo añade al historial. Bloque synchronized mínimo. */
    public void registrarMovimiento(String concepto) {
        // TODO S19: contrato en README.md. Decide qué parte va dentro del bloque.
        throw new UnsupportedOperationException("S19 registrarMovimiento pendiente");
    }

    /** Suma 1 al contador global de todas las cuentas. */
    public void contarOperacion() {
        // TODO S19: contrato en README.md. ¿Qué objeto es común a todas las cuentas?
        throw new UnsupportedOperationException("S19 contarOperacion pendiente");
    }
}
