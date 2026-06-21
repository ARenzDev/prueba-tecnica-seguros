package com.seguro.polizas.controller;

import com.seguro.polizas.dto.CoreEventoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Mock del servicio CORE transaccional legado.
 *
 * En producción, este endpoint sería un servicio externo en WebLogic.
 * Aquí simula la recepción de eventos y los registra en logs.
 *
 * Este endpoint está EXENTO de validación de API Key (es interno).
 */
@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    private static final Logger log = LoggerFactory.getLogger(CoreMockController.class);

    /**
     * Recibe un evento del sistema de pólizas y lo registra en logs.
     *
     * POST /core-mock/evento
     * Body: { "evento": "ACTUALIZACION", "polizaId": 555 }
     */
    @PostMapping("/evento")
    public ResponseEntity<Map<String, Object>> recibirEvento(@RequestBody CoreEventoRequest request) {
        log.info("======================================================");
        log.info("  CORE MOCK - Evento recibido");
        log.info("  Tipo de evento : {}", request.evento());
        log.info("  Póliza ID      : {}", request.polizaId());
        log.info("  Timestamp      : {}", LocalDateTime.now());
        log.info("  Estado         : Procesado (simulado)");
        log.info("======================================================");

        return ResponseEntity.ok(Map.of(
                "status", "OK",
                "mensaje", "Evento registrado en el CORE (mock)",
                "evento", request.evento(),
                "polizaId", request.polizaId()
        ));
    }
}
