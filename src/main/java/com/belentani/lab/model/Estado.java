package com.belentani.lab.model;

/** Estados del ciclo de vida de una tarea. */
public enum Estado {
    PENDIENTE,
    EN_CURSO,
    HECHA;

    /** Etiqueta legible en español. */
    public String etiqueta() {
        return switch (this) {
            case PENDIENTE -> "pendiente";
            case EN_CURSO -> "en curso";
            case HECHA -> "hecha";
        };
    }
}
