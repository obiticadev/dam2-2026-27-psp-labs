// MUTANTE S25/origen-primero: bloquea origen y después destino (orden según la llamada)
package estudio.s25;

/** Transferencias entre cuentas, cada una con su cerrojo. */
public class Banco {

    /**
     * Mueve 'cantidad' de origen a destino si hay saldo.
     *
     * @throws IllegalArgumentException si origen y destino son la misma cuenta
     */
    public ResultadoTransferencia transferir(CuentaBancaria origen, CuentaBancaria destino, int cantidad) {
        if (origen == destino) {
            throw new IllegalArgumentException("Origen y destino son la misma cuenta");
        }
        CuentaBancaria primera = origen;
        CuentaBancaria segunda = primera == origen ? destino : origen;
        ResultadoTransferencia resultado;
        primera.cerrojo.lock();
        try {
            segunda.cerrojo.lock();
            try {
                if (origen.saldo >= cantidad) {
                    origen.saldo -= cantidad;
                    destino.saldo += cantidad;
                    resultado = ResultadoTransferencia.TRANSFERIDA;
                } else {
                    resultado = ResultadoTransferencia.SALDO_INSUFICIENTE;
                }
            } finally {
                segunda.cerrojo.unlock();
            }
        } finally {
            primera.cerrojo.unlock();
        }
        return resultado;
    }
}
