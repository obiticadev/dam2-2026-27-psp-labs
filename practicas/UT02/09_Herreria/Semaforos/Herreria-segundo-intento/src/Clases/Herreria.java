package Clases;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.Semaphore;

public class Herreria {
    private final String[] listaArmas = { "Espada", "Hacha", "Martillo" };
    private final double[] listaPrecios = { 2, 5, 7 };
    private final int MAX_CAPACIDAD_COFRE = 20;
    private final Deque<String> cofre = new ArrayDeque<>();
    private final int MAX_PERMISOS_HERRERIA = 3;
    private Semaphore semaphoreCofre = new Semaphore(MAX_PERMISOS_HERRERIA);
    private final Ciclo ciclo;

    public Herreria(Ciclo ciclo) {
        this.ciclo = ciclo;
    }

    public boolean meter(String arma) {
        boolean metido = false;
        ciclo.semaphoreEsDeDia.acquireUninterruptibly();
        Guardia.semaphoreGuardiaEsDespierto.acquireUninterruptibly();
        semaphoreCofre.acquireUninterruptibly();

        if (ciclo.esDeDia && !Guardia.esDespierto && cofre.size() < MAX_CAPACIDAD_COFRE) {
            if (semaphoreCofre.tryAcquire(MAX_PERMISOS_HERRERIA - 1)) {
                cofre.push(arma);
                metido = true;
                semaphoreCofre.release(MAX_PERMISOS_HERRERIA - 1);
            }
        }

        semaphoreCofre.release();
        Guardia.semaphoreGuardiaEsDespierto.release();
        ciclo.semaphoreEsDeDia.release();

        return metido;
    }

    public String retirar() {
        String retirado = null;

        ciclo.semaphoreEsDeDia.acquireUninterruptibly();
        Guardia.semaphoreGuardiaEsDespierto.acquireUninterruptibly();
        semaphoreCofre.acquireUninterruptibly();

        if (ciclo.esDeDia && !Guardia.esDespierto && !cofre.isEmpty()) {
            if (semaphoreCofre.tryAcquire(MAX_PERMISOS_HERRERIA - 1)) {
                retirado = cofre.pollLast();
                semaphoreCofre.release(MAX_PERMISOS_HERRERIA - 1);
            }
        }

        semaphoreCofre.release();
        Guardia.semaphoreGuardiaEsDespierto.release();
        ciclo.semaphoreEsDeDia.release();
        return retirado;
    }

    public Deque<String> retirarTodo() {
        Deque<String> listaRetirada = new ArrayDeque<>();
        ciclo.semaphoreEsDeDia.acquireUninterruptibly();
        Guardia.semaphoreGuardiaEsDespierto.acquireUninterruptibly();
        semaphoreCofre.acquireUninterruptibly();
        try {
            if (!ciclo.esDeDia && !Guardia.esDespierto && !cofre.isEmpty()) {
                listaRetirada.addAll(cofre);
                cofre.clear();
            }
        } finally {
            semaphoreCofre.release();
            Guardia.semaphoreGuardiaEsDespierto.release();
            ciclo.semaphoreEsDeDia.release();
        }
        return listaRetirada;
    }

    public String[] getListaArmas() {
        return listaArmas;
    }

    public double[] getListaPrecios() {
        return listaPrecios;
    }

}
