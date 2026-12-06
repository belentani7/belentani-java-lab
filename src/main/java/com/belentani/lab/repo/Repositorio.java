package com.belentani.lab.repo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repositorio genérico en memoria, seguro para concurrencia.
 * Usa ConcurrentHashMap para soportar escrituras concurrentes desde
 * hilos virtuales sin bloqueos externos.
 *
 * @param <T> tipo de entidad almacenada
 */
public final class Repositorio<T> {

    private final Map<String, T> datos = new ConcurrentHashMap<>();

    public void guardar(String id, T valor) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id vacio");
        }
        datos.put(id, valor);
    }

    public Optional<T> buscar(String id) {
        return Optional.ofNullable(datos.get(id));
    }

    public boolean eliminar(String id) {
        return datos.remove(id) != null;
    }

    public List<T> todos() {
        return new ArrayList<>(datos.values());
    }

    public int tamano() {
        return datos.size();
    }

    public boolean existe(String id) {
        return datos.containsKey(id);
    }
}
