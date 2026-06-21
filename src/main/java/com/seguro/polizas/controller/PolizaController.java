package com.seguro.polizas.controller;

import com.seguro.polizas.dto.RenovacionResponse;
import com.seguro.polizas.dto.RiesgoRequest;
import com.seguro.polizas.model.*;
import com.seguro.polizas.service.PolizaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de pólizas.
 *
 * Endpoints:
 * - GET  /polizas                → Listar pólizas (filtros opcionales)
 * - GET  /polizas/{id}/riesgos   → Listar riesgos de una póliza
 * - POST /polizas/{id}/renovar   → Renovar póliza
 * - POST /polizas/{id}/cancelar  → Cancelar póliza
 * - POST /polizas/{id}/riesgos   → Agregar riesgo (solo colectivas)
 */
@RestController
@RequestMapping("/polizas")
@RequiredArgsConstructor
public class PolizaController {

    private final PolizaService polizaService;

    /**
     * Lista pólizas con filtros opcionales por tipo y estado.
     * Ejemplo: GET /polizas?tipo=INDIVIDUAL&estado=ACTIVA
     */
    @GetMapping
    public ResponseEntity<List<Poliza>> listar(
            @RequestParam(required = false) TipoPoliza tipo,
            @RequestParam(required = false) EstadoPoliza estado) {
        return ResponseEntity.ok(polizaService.listarPolizas(tipo, estado));
    }

    /**
     * Lista los riesgos asociados a una póliza.
     * Ejemplo: GET /polizas/2/riesgos
     */
    @GetMapping("/{id}/riesgos")
    public ResponseEntity<List<Riesgo>> listarRiesgos(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.listarRiesgos(id));
    }

    /**
     * Renueva una póliza incrementando canon por IPC y extendiendo vigencia.
     * Ejemplo: POST /polizas/1/renovar
     */
    @PostMapping("/{id}/renovar")
    public ResponseEntity<RenovacionResponse> renovar(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.renovarPoliza(id));
    }

    /**
     * Cancela una póliza y todos sus riesgos asociados.
     * Ejemplo: POST /polizas/1/cancelar
     */
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Poliza> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.cancelarPoliza(id));
    }

    /**
     * Agrega un nuevo riesgo a una póliza COLECTIVA.
     * Falla con 422 si la póliza es INDIVIDUAL o está CANCELADA.
     * Ejemplo: POST /polizas/2/riesgos
     */
    @PostMapping("/{id}/riesgos")
    public ResponseEntity<Riesgo> agregarRiesgo(
            @PathVariable Long id,
            @RequestBody @Valid RiesgoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(polizaService.agregarRiesgo(id, request));
    }
}
