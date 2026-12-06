package com.belentani.lab.model;

import java.util.Objects;

/** Tarea que se repite cada cierto número de días. */
public record TareaRecurrente(
        String id,
        String titulo,
        Estado estado,
        Prioridad prioridad,
        int cadaDias) implements Tarea {

    public TareaRecurrente {
        TareaSimple.validarId(id);
        TareaSimple.validarTitulo(titulo);
        Objects.requireNonNull(estado, "estado");
        Objects.requireNonNull(prioridad, "prioridad");
        if (cadaDias <= 0) {
            throw new IllegalArgumentException("cadaDias debe ser positivo");
        }
    }
}
