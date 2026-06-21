package com.seguro.polizas.service;

import com.seguro.polizas.dto.RenovacionResponse;
import com.seguro.polizas.dto.RiesgoRequest;
import com.seguro.polizas.exception.BusinessException;
import com.seguro.polizas.exception.ResourceNotFoundException;
import com.seguro.polizas.integration.CoreAdapter;
import com.seguro.polizas.model.*;
import com.seguro.polizas.repository.PolizaRepository;
import com.seguro.polizas.repository.RiesgoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Servicio que contiene toda la lógica de negocio para la gestión de pólizas y riesgos.
 *
 * Reglas de negocio implementadas:
 * - No se puede renovar una póliza CANCELADA.
 * - No se pueden agregar riesgos a una póliza INDIVIDUAL.
 * - No se pueden agregar riesgos a una póliza CANCELADA.
 * - Cancelar una póliza cancela todos sus riesgos.
 * - No se puede cancelar un riesgo de póliza INDIVIDUAL directamente.
 * - Toda modificación de estado notifica al CORE transaccional.
 */
@Service
@RequiredArgsConstructor
public class PolizaService {

    private static final Logger log = LoggerFactory.getLogger(PolizaService.class);

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final CoreAdapter coreAdapter;

    @Value("${app.ipc}")
    private BigDecimal ipc;

    // ==================== LISTAR PÓLIZAS ====================

    /**
     * Lista pólizas con filtros opcionales por tipo y estado.
     * Si no se envía ningún filtro, retorna todas.
     */
    public List<Poliza> listarPolizas(TipoPoliza tipo, EstadoPoliza estado) {
        if (tipo != null && estado != null) {
            return polizaRepository.findByTipoAndEstado(tipo, estado);
        } else if (tipo != null) {
            return polizaRepository.findByTipo(tipo);
        } else if (estado != null) {
            return polizaRepository.findByEstado(estado);
        }
        return polizaRepository.findAll();
    }

    // ==================== LISTAR RIESGOS ====================

    /**
     * Lista los riesgos asociados a una póliza.
     *
     * @throws ResourceNotFoundException si la póliza no existe
     */
    public List<Riesgo> listarRiesgos(Long polizaId) {
        if (!polizaRepository.existsById(polizaId)) {
            throw new ResourceNotFoundException("Póliza no encontrada con id: " + polizaId);
        }
        return riesgoRepository.findByPolizaId(polizaId);
    }

    // ==================== RENOVAR PÓLIZA ====================

    /**
     * Renueva una póliza:
     * 1. Incrementa el canon mensual según el IPC configurado.
     * 2. Recalcula la prima = canon nuevo × meses de vigencia.
     * 3. Extiende la vigencia por el mismo periodo.
     * 4. Cambia estado a RENOVADA.
     * 5. Notifica al CORE transaccional.
     *
     * @throws ResourceNotFoundException si la póliza no existe
     * @throws BusinessException si la póliza está CANCELADA
     */
    @Transactional
    public RenovacionResponse renovarPoliza(Long polizaId) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + polizaId));

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se puede renovar una póliza en estado CANCELADA");
        }

        BigDecimal canonAnterior = poliza.getCanonMensual();

        // Incremento por IPC: canon_nuevo = canon_anterior × (1 + IPC)
        BigDecimal incremento = canonAnterior.multiply(ipc).setScale(2, RoundingMode.HALF_UP);
        BigDecimal canonNuevo = canonAnterior.add(incremento).setScale(2, RoundingMode.HALF_UP);

        // Prima = canon_nuevo × meses_vigencia
        BigDecimal primaNueva = canonNuevo
                .multiply(BigDecimal.valueOf(poliza.getMesesVigencia()))
                .setScale(2, RoundingMode.HALF_UP);

        poliza.setCanonMensual(canonNuevo);
        poliza.setPrima(primaNueva);
        poliza.setEstado(EstadoPoliza.RENOVADA);
        poliza.setFechaInicio(poliza.getFechaFin());
        poliza.setFechaFin(poliza.getFechaFin().plusMonths(poliza.getMesesVigencia()));

        polizaRepository.save(poliza);

        log.info("Póliza {} renovada: canon {} → {}, prima {}", polizaId, canonAnterior, canonNuevo, primaNueva);

        // Notificar al CORE transaccional
        coreAdapter.notificarCore("RENOVACION", poliza.getId());

        return new RenovacionResponse(
                poliza.getId(),
                poliza.getEstado().name(),
                canonAnterior,
                canonNuevo,
                primaNueva,
                poliza.getFechaFin()
        );
    }

    // ==================== CANCELAR PÓLIZA ====================

    /**
     * Cancela una póliza y TODOS sus riesgos asociados.
     *
     * @throws ResourceNotFoundException si la póliza no existe
     * @throws BusinessException si la póliza ya está CANCELADA
     */
    @Transactional
    public Poliza cancelarPoliza(Long polizaId) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + polizaId));

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("La póliza ya se encuentra en estado CANCELADA");
        }

        poliza.setEstado(EstadoPoliza.CANCELADA);

        // Regla: cancelar póliza cancela TODOS sus riesgos
        poliza.getRiesgos().forEach(riesgo -> riesgo.setEstado(EstadoRiesgo.CANCELADO));

        polizaRepository.save(poliza);

        log.info("Póliza {} cancelada junto con {} riesgos", polizaId, poliza.getRiesgos().size());

        coreAdapter.notificarCore("CANCELACION", poliza.getId());

        return poliza;
    }

    // ==================== AGREGAR RIESGO ====================

    /**
     * Agrega un nuevo riesgo a una póliza COLECTIVA.
     *
     * @throws ResourceNotFoundException si la póliza no existe
     * @throws BusinessException si la póliza es INDIVIDUAL
     * @throws BusinessException si la póliza está CANCELADA
     */
    @Transactional
    public Riesgo agregarRiesgo(Long polizaId, RiesgoRequest request) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + polizaId));

        if (poliza.getTipo() == TipoPoliza.INDIVIDUAL) {
            throw new BusinessException("No se pueden agregar riesgos a una póliza INDIVIDUAL");
        }

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se pueden agregar riesgos a una póliza CANCELADA");
        }

        Riesgo riesgo = Riesgo.builder()
                .poliza(poliza)
                .descripcion(request.descripcion())
                .arrendatario(request.arrendatario())
                .arrendador(request.arrendador())
                .canonMensual(request.canonMensual())
                .estado(EstadoRiesgo.ACTIVO)
                .build();

        riesgo = riesgoRepository.save(riesgo);

        log.info("Riesgo {} agregado a póliza colectiva {}", riesgo.getId(), polizaId);

        coreAdapter.notificarCore("ACTUALIZACION", poliza.getId());

        return riesgo;
    }

    // ==================== CANCELAR RIESGO ====================

    /**
     * Cancela un riesgo individual de una póliza COLECTIVA.
     * Para pólizas individuales, se debe cancelar la póliza directamente.
     *
     * @throws ResourceNotFoundException si el riesgo no existe
     * @throws BusinessException si el riesgo pertenece a una póliza INDIVIDUAL
     * @throws BusinessException si el riesgo ya está CANCELADO
     */
    @Transactional
    public Riesgo cancelarRiesgo(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new ResourceNotFoundException("Riesgo no encontrado con id: " + riesgoId));

        if (riesgo.getPoliza().getTipo() == TipoPoliza.INDIVIDUAL) {
            throw new BusinessException(
                    "No se puede cancelar un riesgo de póliza INDIVIDUAL directamente. Cancele la póliza.");
        }

        if (riesgo.getEstado() == EstadoRiesgo.CANCELADO) {
            throw new BusinessException("El riesgo ya se encuentra en estado CANCELADO");
        }

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        riesgoRepository.save(riesgo);

        log.info("Riesgo {} cancelado de póliza {}", riesgoId, riesgo.getPoliza().getId());

        coreAdapter.notificarCore("CANCELACION_RIESGO", riesgo.getPoliza().getId());

        return riesgo;
    }
}
