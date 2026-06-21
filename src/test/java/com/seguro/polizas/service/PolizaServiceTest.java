package com.seguro.polizas.service;

import com.seguro.polizas.dto.RiesgoRequest;
import com.seguro.polizas.exception.BusinessException;
import com.seguro.polizas.exception.ResourceNotFoundException;
import com.seguro.polizas.model.EstadoPoliza;
import com.seguro.polizas.model.EstadoRiesgo;
import com.seguro.polizas.model.TipoPoliza;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para PolizaService.
 * Usa @DirtiesContext para reiniciar el contexto (y la BD en memoria)
 * después de cada test, garantizando independencia entre pruebas.
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PolizaServiceTest {

    @Autowired
    private PolizaService polizaService;

    // ==================== LISTAR ====================

    @Nested
    @DisplayName("Listar Pólizas")
    class ListarPolizas {

        @Test
        @DisplayName("Sin filtros retorna todas las pólizas")
        void sinFiltros_retornaTodas() {
            var result = polizaService.listarPolizas(null, null);
            assertEquals(3, result.size());
        }

        @Test
        @DisplayName("Filtrar por tipo INDIVIDUAL")
        void porTipo_filtraCorrectamente() {
            var result = polizaService.listarPolizas(TipoPoliza.INDIVIDUAL, null);
            assertEquals(2, result.size());
            assertTrue(result.stream().allMatch(p -> p.getTipo() == TipoPoliza.INDIVIDUAL));
        }

        @Test
        @DisplayName("Filtrar por estado ACTIVA")
        void porEstado_filtraCorrectamente() {
            var result = polizaService.listarPolizas(null, EstadoPoliza.ACTIVA);
            assertTrue(result.stream().allMatch(p -> p.getEstado() == EstadoPoliza.ACTIVA));
        }

        @Test
        @DisplayName("Filtrar por tipo y estado combinados")
        void porTipoYEstado_filtraCorrectamente() {
            var result = polizaService.listarPolizas(TipoPoliza.INDIVIDUAL, EstadoPoliza.ACTIVA);
            assertEquals(1, result.size());
        }
    }

    // ==================== RENOVAR ====================

    @Nested
    @DisplayName("Renovar Póliza")
    class RenovarPoliza {

        @Test
        @DisplayName("Renovar póliza activa incrementa canon y prima")
        void activa_incrementaCanonYPrima() {
            var response = polizaService.renovarPoliza(1L);

            assertEquals("RENOVADA", response.estado());
            assertTrue(response.canonNuevo().compareTo(response.canonAnterior()) > 0);
            assertNotNull(response.primaNueva());
            assertNotNull(response.nuevaFechaFin());
        }

        @Test
        @DisplayName("No se puede renovar una póliza cancelada")
        void cancelada_lanzaExcepcion() {
            assertThrows(BusinessException.class, () -> polizaService.renovarPoliza(3L));
        }

        @Test
        @DisplayName("Renovar póliza inexistente lanza 404")
        void inexistente_lanzaNotFound() {
            assertThrows(ResourceNotFoundException.class, () -> polizaService.renovarPoliza(999L));
        }
    }

    // ==================== CANCELAR PÓLIZA ====================

    @Nested
    @DisplayName("Cancelar Póliza")
    class CancelarPoliza {

        @Test
        @DisplayName("Cancelar póliza cancela todos sus riesgos")
        void cancelaTodosLosRiesgos() {
            var poliza = polizaService.cancelarPoliza(2L);

            assertEquals(EstadoPoliza.CANCELADA, poliza.getEstado());
            poliza.getRiesgos().forEach(r ->
                    assertEquals(EstadoRiesgo.CANCELADO, r.getEstado()));
        }

        @Test
        @DisplayName("No se puede cancelar una póliza ya cancelada")
        void yaCancelada_lanzaExcepcion() {
            assertThrows(BusinessException.class, () -> polizaService.cancelarPoliza(3L));
        }
    }

    // ==================== AGREGAR RIESGO ====================

    @Nested
    @DisplayName("Agregar Riesgo")
    class AgregarRiesgo {

        private final RiesgoRequest requestValido = new RiesgoRequest(
                "Oficina 5 - Torre Norte",
                "Laura Gómez",
                "Inversiones SAS",
                BigDecimal.valueOf(2500000)
        );

        @Test
        @DisplayName("Agregar riesgo a póliza colectiva exitosamente")
        void aColectiva_exitoso() {
            var riesgo = polizaService.agregarRiesgo(2L, requestValido);

            assertNotNull(riesgo.getId());
            assertEquals(EstadoRiesgo.ACTIVO, riesgo.getEstado());
            assertEquals("Oficina 5 - Torre Norte", riesgo.getDescripcion());
        }

        @Test
        @DisplayName("No se puede agregar riesgo a póliza individual")
        void aIndividual_lanzaExcepcion() {
            assertThrows(BusinessException.class,
                    () -> polizaService.agregarRiesgo(1L, requestValido));
        }

        @Test
        @DisplayName("No se puede agregar riesgo a póliza cancelada")
        void aCancelada_lanzaExcepcion() {
            assertThrows(BusinessException.class,
                    () -> polizaService.agregarRiesgo(3L, requestValido));
        }
    }

    // ==================== CANCELAR RIESGO ====================

    @Nested
    @DisplayName("Cancelar Riesgo")
    class CancelarRiesgo {

        @Test
        @DisplayName("Cancelar riesgo de póliza colectiva exitosamente")
        void deColectiva_exitoso() {
            var riesgo = polizaService.cancelarRiesgo(2L);
            assertEquals(EstadoRiesgo.CANCELADO, riesgo.getEstado());
        }

        @Test
        @DisplayName("No se puede cancelar riesgo de póliza individual directamente")
        void deIndividual_lanzaExcepcion() {
            assertThrows(BusinessException.class, () -> polizaService.cancelarRiesgo(1L));
        }

        @Test
        @DisplayName("No se puede cancelar riesgo ya cancelado")
        void yaCancelado_lanzaExcepcion() {
            assertThrows(BusinessException.class, () -> polizaService.cancelarRiesgo(5L));
        }
    }
}
