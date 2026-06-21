package com.seguro.polizas.integration;

import com.seguro.polizas.dto.CoreEventoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Adaptador de integración con el CORE transaccional legado.
 *
 * Cada vez que una póliza o riesgo cambia de estado, se notifica al CORE
 * a través de este adapter. Si la llamada falla, se registra el error en logs
 * pero NO se interrumpe la operación principal (fallo silencioso / resiliente).
 *
 * En producción, este adapter se conectaría a la capa media en WebLogic.
 * Aquí usa un endpoint mock dentro de la misma aplicación.
 */
@Component
public class CoreAdapter {

    private static final Logger log = LoggerFactory.getLogger(CoreAdapter.class);

    private final RestTemplate restTemplate;
    private final String coreMockUrl;

    public CoreAdapter(RestTemplate restTemplate,
                       @Value("${app.core-mock.url}") String coreMockUrl) {
        this.restTemplate = restTemplate;
        this.coreMockUrl = coreMockUrl;
    }

    /**
     * Notifica al CORE sobre un cambio de estado en una póliza.
     *
     * @param evento   tipo de evento (RENOVACION, CANCELACION, ACTUALIZACION, etc.)
     * @param polizaId identificador de la póliza afectada
     */
    public void notificarCore(String evento, Long polizaId) {
        try {
            CoreEventoRequest request = new CoreEventoRequest(evento, polizaId);
            restTemplate.postForEntity(coreMockUrl, request, String.class);
            log.info("CORE notificado exitosamente: evento={}, polizaId={}", evento, polizaId);
        } catch (Exception e) {
            // Fallo silencioso: la operación principal NO debe fallar por el CORE
            log.error("Error al notificar al CORE (operación NO interrumpida): evento={}, polizaId={}, error={}",
                    evento, polizaId, e.getMessage());
        }
    }
}
