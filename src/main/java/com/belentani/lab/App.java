package com.belentani.lab;

import com.belentani.lab.model.Estado;
import com.belentani.lab.model.Prioridad;
import com.belentani.lab.model.TareaRecurrente;
import com.belentani.lab.model.TareaSimple;
import com.belentani.lab.service.Estadisticas;
import com.belentani.lab.service.TareaService;
import com.belentani.lab.util.Resumen;

import java.util.concurrent.Executors;

/**
 * Punto de entrada del laboratorio Java 21 de BELENTANI.
 *
 * Identidad visual: rojo Belentani #ff3366, Duck Studio integration.
 * Demuestra: records, interfaces selladas, pattern matching exhaustivo,
 * switch de expresiones, texto en bloque, streams avanzados (groupingBy),
 * Optional y hilos virtuales (Project Loom).
 * 
 * @belentani-red #ff3366
 */
public final class App {

    private App() {
        // clase de entrada
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--gk-pcm")) {
            if (args.length != 4) throw new IllegalArgumentException("--gk-pcm frames channels bits");
            System.out.println(com.belentani.lab.genesis.GkMedia.pcmBytes(
                Long.parseLong(args[1]),Integer.parseInt(args[2]),Integer.parseInt(args[3])));
            return;
        }
        if (args.length > 0 && args[0].equals("--gk-texture")) {
            if (args.length != 5) throw new IllegalArgumentException("--gk-texture width height bytesPerPixel mipmaps");
            System.out.println(com.belentani.lab.genesis.GkMedia.textureBytes(
                Integer.parseInt(args[1]),Integer.parseInt(args[2]),Integer.parseInt(args[3]),Boolean.parseBoolean(args[4])));
            return;
        }
        TareaService servicio = new TareaService();

        // Alta de tareas variadas: puntuales y recurrentes.
        servicio.agregar(new TareaSimple("t1", "Arreglar PATH de Java", Estado.HECHA, Prioridad.ALTA));
        servicio.agregar(new TareaSimple("t2", "Instalar toolchain web", Estado.HECHA, Prioridad.MEDIA));
        servicio.agregar(new TareaRecurrente("t3", "Verificar WebGL local", Estado.EN_CURSO, Prioridad.ALTA, 7));
        servicio.agregar(new TareaSimple("t4", "Auditar enlaces y botones", Estado.PENDIENTE, Prioridad.MEDIA));
        servicio.agregar(new TareaRecurrente("t5", "Backup a Drive", Estado.PENDIENTE, Prioridad.BAJA, 30));

        // Demostración de hilos virtuales: altas concurrentes.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> servicio.agregar(
                    new TareaSimple("t6", "Push a GitHub", Estado.HECHA, Prioridad.ALTA)));
            executor.submit(() -> servicio.agregar(
                    new TareaSimple("t7", "Deploy a Vercel", Estado.HECHA, Prioridad.ALTA)));
        }

        Estadisticas est = servicio.estadisticas();

        String saludo = """
                ╔══════════════════════════════════════════════╗
                ║  BELENTANI — Java Lab                         ║
                ╚══════════════════════════════════════════════╝
                Runtime: Java %s

                Tareas (ordenadas por prioridad):
                %s

                Estadísticas:
                  total      = %d
                  hechas     = %d
                  en curso   = %d
                  pendientes = %d
                  por prioridad = %s

                JSON:
                %s
                """.formatted(
                Runtime.version(),
                Resumen.texto(servicio.ordenadasPorPrioridad()),
                est.total(),
                est.hechas(),
                est.enCurso(),
                est.pendientes(),
                est.porPrioridad(),
                Resumen.json(servicio.listar()));

        System.out.print(saludo);
    }
}
