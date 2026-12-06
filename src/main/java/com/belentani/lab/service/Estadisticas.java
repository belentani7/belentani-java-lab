package com.belentani.lab.service;

import java.util.Map;

/** Instantánea de métricas de un conjunto de tareas. */
public record Estadisticas(
        int total,
        int hechas,
        int enCurso,
        int pendientes,
        Map<String, Long> porPrioridad) {
}
