package estudio.s09;

/** Resultado de intentar entrar en una cabina. */
public enum ResultadoProbador {
    /** Se ha conseguido una cabina (un permiso): habrá que llamar a salir(). */
    DENTRO,
    /** Todas las cabinas estaban ocupadas en ese instante; no se ha conseguido nada. */
    OCUPADO
}
