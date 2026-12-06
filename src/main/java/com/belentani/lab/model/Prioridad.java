package com.belentani.lab.model;

/** Prioridad con peso numérico para ordenar. */
public enum Prioridad {
    BAJA(1),
    MEDIA(2),
    ALTA(3);

    private final int peso;

    Prioridad(int peso) {
        this.peso = peso;
    }

    public int peso() {
        return peso;
    }
}
