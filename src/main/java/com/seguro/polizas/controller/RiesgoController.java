package com.seguro.polizas.controller;

import com.seguro.polizas.model.Riesgo;
import com.seguro.polizas.service.PolizaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para operaciones sobre riesgos individuales.
 *
 * Endpoints:
 * - POST /riesgos/{id}/cancelar → Cancelar un riesgo (solo en pólizas colectivas)
 */
@RestController
@RequestMapping("/riesgos")
@RequiredArgsConstructor
public class RiesgoController {

    private final PolizaService polizaService;

    /**
     * Cancela un riesgo específico.
     * Solo aplica a riesgos de pólizas COLECTIVAS.
     * Para pólizas individuales, se debe cancelar la póliza directamente.
     */
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Riesgo> cancelarRiesgo(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.cancelarRiesgo(id));
    }
}
