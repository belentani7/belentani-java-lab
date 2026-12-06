package com.belentani.lab.service;

import com.belentani.lab.model.Estado;
import com.belentani.lab.model.Prioridad;
import com.belentani.lab.model.Tarea;
import com.belentani.lab.repo.Repositorio;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Lógica de negocio sobre tareas: alta, consulta, filtrado, orden y métricas. */
public final class TareaService {

    private final Repositorio<Tarea> repo = new Repositorio<>();

    public void agregar(Tarea tarea) {
        repo.guardar(tarea.id(), tarea);
    }

    public Optional<Tarea> porId(String id) {
        return repo.buscar(id);
    }

    public List<Tarea> listar() {
        return repo.todos();
    }

    public List<Tarea> filtrar(Prioridad prioridad) {
        return repo.todos().stream()
                .filter(t -> t.prioridad() == prioridad)
                .toList();
    }

    public List<Tarea> porEstado(Estado estado) {
        return repo.todos().stream()
                .filter(t -> t.estado() == estado)
                .toList();
    }

    /** Orden descendente por peso de prioridad y luego por título. */
    public List<Tarea> ordenadasPorPrioridad() {
        return repo.todos().stream()
                .sorted(Comparator
                        .comparingInt((Tarea t) -> t.prioridad().peso()).reversed()
                        .thenComparing(Tarea::titulo))
                .toList();
    }

    public Optional<Tarea> buscarPorTitulo(String titulo) {
        return repo.todos().stream()
                .filter(t -> t.titulo().equalsIgnoreCase(titulo))
                .findFirst();
    }

    public Estadisticas estadisticas() {
        List<Tarea> todas = repo.todos();
        Map<String, Long> porPrio = todas.stream()
                .collect(Collectors.groupingBy(t -> t.prioridad().name(), Collectors.counting()));
        int hechas = (int) todas.stream().filter(Tarea::estaHecha).count();
        int enCurso = (int) todas.stream().filter(t -> t.estado() == Estado.EN_CURSO).count();
        int pendientes = (int) todas.stream().filter(t -> t.estado() == Estado.PENDIENTE).count();
        return new Estadisticas(todas.size(), hechas, enCurso, pendientes, porPrio);
    }

    public boolean eliminar(String id) {
        return repo.eliminar(id);
    }

    public int total() {
        return repo.tamano();
    }
}
