package estudio.s11;

/** Resultado de un único intento de meter o sacar. */
public enum ResultadoIntento {
    /** Se ha modificado el dispensador con los N permisos. */
    HECHO,
    /** No había hueco (solo meter). Nada cambia; no tiene sentido reintentar enseguida. */
    LLENO,
    /** No había unidades (solo sacar). Nada cambia. */
    VACIO,
    /** Había hueco/unidades, pero otro hilo retenía permisos: reintentar más tarde. */
    OCUPADO
}
