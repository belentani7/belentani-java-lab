# java-lab — BELENTANI Java 21 Lab

Proyecto Java 21 de máxima calidad sin dependencias externas de runtime (solo JUnit 5 para tests).
Demuestra las capacidades modernas del lenguaje aplicadas a un gestor de tareas real.

## Características

- **Interfaces selladas** (`sealed interface Tarea`) con dos subtipos: `TareaSimple` y `TareaRecurrente`.
- **Pattern matching exhaustivo** en `switch` sobre la interfaz sellada (sin `default`).
- **Records** con validación en el constructor compacto (`Objects.requireNonNull`, campos no vacíos, intervalo positivo).
- **Repository genérico** `<T>` sobre `ConcurrentHashMap` (seguro para concurrencia).
- **Service** con filtrado por prioridad/estado, ordenamiento, estadísticas (`groupingBy`) y Optional.
- **Virtual threads** (`Executors.newVirtualThreadPerTaskExecutor`) para altas concurrentes.
- **Serialización** a texto legible y a JSON compacto con escape correcto.
- **Enums** con método `etiqueta()` y peso numérico.

## Requisitos

- Java 21+ (verificado con OpenJDK 21.0.13)
- Maven 3.9+ (verificado con 3.10.2)

El `maven-enforcer-plugin` falla el build si la JVM es anterior a 21.

## Ejecutar

```powershell
mvn -B package        # compila + tests
java -jar target/java-lab.jar
```

## Tests

Suite JUnit 5 organizada en grupos (`@Nested`): Modelo, Servicio, Repositorio, Serialización.
Usa `@ParameterizedTest` sobre el enum `Estado`.

```
Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
```

## Estructura

```
src/main/java/com/belentani/lab/
  App.java                      entrada + demo de virtual threads
  model/Estado.java             enum con etiqueta()
  model/Prioridad.java          enum con peso()
  model/Tarea.java              sealed interface
  model/TareaSimple.java        record puntual
  model/TareaRecurrente.java    record recurrente
  repo/Repositorio.java         repositorio genérico concurrente
  service/Estadisticas.java     record de métricas
  service/TareaService.java     lógica de negocio
  util/Resumen.java             texto + JSON + pattern matching
src/test/java/com/belentani/lab/
  AppTest.java                  suite exhaustiva
```

## Licencia

MIT (código © Pedro Marcos Santos Belentani).


## 🌌 Módulo Integrado BELENTANI MAX+ (Tutor IA, Voz Humana y Terminal Win)
- **Tutor IA Adaptativo**: Asistencia pedagógica y técnica integrada.
- **Voz Humana de Artista**: Síntesis de voz con perfil Belentani (andrógino sutil, close-mic, -14 LUFS).
- **Terminal Windows 11 Simulada**: Interfaz de comandos interactiva integrada.
