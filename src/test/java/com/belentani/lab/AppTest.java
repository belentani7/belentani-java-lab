package com.belentani.lab;

import com.belentani.lab.model.Estado;
import com.belentani.lab.model.Prioridad;
import com.belentani.lab.model.TareaRecurrente;
import com.belentani.lab.model.TareaSimple;
import com.belentani.lab.repo.Repositorio;
import com.belentani.lab.service.Estadisticas;
import com.belentani.lab.service.TareaService;
import com.belentani.lab.util.Resumen;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    @Nested
    @DisplayName("Modelo y validación")
    class Modelo {

        @ParameterizedTest
        @EnumSource(Estado.class)
        @DisplayName("cada estado tiene etiqueta no vacía")
        void etiquetasEstado(Estado estado) {
            assertFalse(estado.etiqueta().isBlank());
        }

        @Test
        @DisplayName("un id en blanco es rechazado")
        void idEnBlancoFalla() {
            assertThrows(IllegalArgumentException.class,
                    () -> new TareaSimple("   ", "x", Estado.PENDIENTE, Prioridad.BAJA));
        }

        @Test
        @DisplayName("un titulo en blanco es rechazado")
        void tituloEnBlancoFalla() {
            assertThrows(IllegalArgumentException.class,
                    () -> new TareaSimple("id", "   ", Estado.PENDIENTE, Prioridad.BAJA));
        }

        @Test
        @DisplayName("una tarea recurrente exige intervalo positivo")
        void recurrenteIntervaloPositivo() {
            assertThrows(IllegalArgumentException.class,
                    () -> new TareaRecurrente("id", "x", Estado.PENDIENTE, Prioridad.BAJA, 0));
        }

        @Test
        @DisplayName("record compara por valor")
        void recordIgualdadPorValor() {
            assertEquals(new TareaSimple("x", "y", Estado.HECHA, Prioridad.ALTA),
                    new TareaSimple("x", "y", Estado.HECHA, Prioridad.ALTA));
        }

        @Test
        @DisplayName("prioridad tiene peso creciente")
        void pesoPrioridad() {
            assertTrue(Prioridad.ALTA.peso() > Prioridad.MEDIA.peso());
            assertTrue(Prioridad.MEDIA.peso() > Prioridad.BAJA.peso());
        }
    }

    @Nested
    @DisplayName("Servicio de tareas")
    class Servicio {

        private TareaService servicioPoblado() {
            TareaService s = new TareaService();
            s.agregar(new TareaSimple("1", "a", Estado.HECHA, Prioridad.ALTA));
            s.agregar(new TareaSimple("2", "b", Estado.PENDIENTE, Prioridad.BAJA));
            s.agregar(new TareaRecurrente("3", "c", Estado.EN_CURSO, Prioridad.MEDIA, 5));
            return s;
        }

        @Test
        @DisplayName("agrega y recupera por id")
        void agregaYRecupera() {
            TareaService s = servicioPoblado();
            assertEquals(3, s.total());
            assertTrue(s.porId("2").isPresent());
            assertFalse(s.porId("99").isPresent());
        }

        @Test
        @DisplayName("filtra por prioridad")
        void filtraPorPrioridad() {
            TareaService s = servicioPoblado();
            assertEquals(1, s.filtrar(Prioridad.ALTA).size());
            assertEquals(1, s.filtrar(Prioridad.BAJA).size());
        }

        @Test
        @DisplayName("filtra por estado")
        void filtraPorEstado() {
            TareaService s = servicioPoblado();
            assertEquals(1, s.porEstado(Estado.HECHA).size());
            assertEquals(1, s.porEstado(Estado.PENDIENTE).size());
            assertEquals(1, s.porEstado(Estado.EN_CURSO).size());
        }

        @Test
        @DisplayName("ordena por prioridad descendente")
        void ordenaPorPrioridad() {
            TareaService s = servicioPoblado();
            var orden = s.ordenadasPorPrioridad();
            assertEquals("1", orden.get(0).id()); // ALTA primero
            assertEquals("2", orden.get(2).id()); // BAJA al final
        }

        @Test
        @DisplayName("estadísticas cuadran con el total")
        void estadisticasCuadran() {
            Estadisticas est = servicioPoblado().estadisticas();
            assertEquals(3, est.total());
            assertEquals(1, est.hechas());
            assertEquals(1, est.enCurso());
            assertEquals(1, est.pendientes());
            assertEquals(1L, est.porPrioridad().get("ALTA"));
        }

        @Test
        @DisplayName("elimina por id")
        void elimina() {
            TareaService s = servicioPoblado();
            assertTrue(s.eliminar("1"));
            assertFalse(s.eliminar("1"));
            assertEquals(2, s.total());
        }
    }

    @Nested
    @DisplayName("Repositorio genérico")
    class Repo {

        @Test
        @DisplayName("guardar, buscar, eliminar")
        void cicloBasico() {
            Repositorio<String> repo = new Repositorio<>();
            repo.guardar("k", "v");
            assertEquals("v", repo.buscar("k").orElseThrow());
            assertTrue(repo.existe("k"));
            assertTrue(repo.eliminar("k"));
            assertFalse(repo.existe("k"));
        }

        @Test
        @DisplayName("rechaza id vacío")
        void rechazaIdVacio() {
            Repositorio<String> repo = new Repositorio<>();
            assertThrows(IllegalArgumentException.class, () -> repo.guardar("", "v"));
        }
    }

    @Nested
    @DisplayName("Serialización")
    class Serializacion {

        @Test
        @DisplayName("texto describe cada tarea")
        void textoDescribe() {
            String t = Resumen.texto(List.of(
                    new TareaSimple("1", "uno", Estado.HECHA, Prioridad.ALTA)));
            assertTrue(t.contains("- uno: hecha") || t.contains("[ALTA] uno (hecha"));
        }

        @Test
        @DisplayName("json es válido en forma y contiene campos")
        void jsonContieneCampos() {
            String json = Resumen.json(List.of(
                    new TareaRecurrente("1", "rec", Estado.PENDIENTE, Prioridad.MEDIA, 7)));
            assertTrue(json.startsWith("[") && json.endsWith("]"));
            assertTrue(json.contains("\"tipo\":\"recurrente\""));
            assertTrue(json.contains("\"cadaDias\":7"));
        }

        @Test
        @DisplayName("tipo distingue simple y recurrente")
        void tipoPattern() {
            assertEquals("simple", Resumen.tipo(
                    new TareaSimple("1", "a", Estado.HECHA, Prioridad.ALTA)));
            assertEquals("cada 5d", Resumen.tipo(
                    new TareaRecurrente("2", "b", Estado.PENDIENTE, Prioridad.BAJA, 5)));
        }
    }
}
