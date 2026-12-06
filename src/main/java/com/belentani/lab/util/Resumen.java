package com.belentani.lab.util;

import com.belentani.lab.model.Tarea;
import com.belentani.lab.model.TareaRecurrente;
import com.belentani.lab.model.TareaSimple;

import java.util.List;
import java.util.stream.Collectors;

/** Serializa listas de tareas a texto legible o a JSON compacto. */
public final class Resumen {

    private Resumen() {
        // utilidad
    }

    public static String texto(List<Tarea> tareas) {
        return tareas.stream()
                .map(t -> "- [%s] %s (%s, %s)".formatted(
                        t.prioridad(), t.titulo(), t.estado().etiqueta(), tipo(t)))
                .collect(Collectors.joining(System.lineSeparator()));
    }

    /** Pattern matching exhaustivo sobre la interfaz sellada. */
    public static String tipo(Tarea tarea) {
        return switch (tarea) {
            case TareaSimple simple -> "simple";
            case TareaRecurrente recurrente -> "cada " + recurrente.cadaDias() + "d";
        };
    }

    public static String json(List<Tarea> tareas) {
        return tareas.stream()
                .map(Resumen::jsonItem)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String jsonItem(Tarea tarea) {
        String base = "{\"id\":\"%s\",\"titulo\":\"%s\",\"estado\":\"%s\",\"prioridad\":\"%s\"".formatted(
                esc(tarea.id()), esc(tarea.titulo()), tarea.estado(), tarea.prioridad());
        return switch (tarea) {
            case TareaSimple simple -> base + ",\"tipo\":\"simple\"}";
            case TareaRecurrente recurrente ->
                    base + ",\"tipo\":\"recurrente\",\"cadaDias\":" + recurrente.cadaDias() + "}";
        };
    }

    private static String esc(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
