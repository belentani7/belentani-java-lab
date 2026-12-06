package com.belentani.lab.model;

import java.util.Objects;

/** Tarea puntual, sin repetición. */
public record TareaSimple(String id, String titulo, Estado estado, Prioridad prioridad) implements Tarea {

    public TareaSimple {
        validarId(id);
        validarTitulo(titulo);
        Objects.requireNonNull(estado, "estado");
        Objects.requireNonNull(prioridad, "prioridad");
    }

    static void validarId(String id) {
        Objects.requireNonNull(id, "id");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id vacio");
        }
    }

    static void validarTitulo(String titulo) {
        Objects.requireNonNull(titulo, "titulo");
        if (titulo.isBlank()) {
            throw new IllegalArgumentException("titulo vacio");
        }
    }
}
