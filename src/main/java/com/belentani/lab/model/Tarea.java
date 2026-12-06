package com.belentani.lab.model;

/**
 * Interfaz sellada para los tipos de tarea.
 * El compilador conoce todos los subtipos, así que los switch con patrones
 * son exhaustivos sin rama {@code default}.
 */
public sealed interface Tarea permits TareaSimple, TareaRecurrente {

    String id();

    String titulo();

    Estado estado();

    Prioridad prioridad();

    default boolean estaHecha() {
        return estado() == Estado.HECHA;
    }
}
