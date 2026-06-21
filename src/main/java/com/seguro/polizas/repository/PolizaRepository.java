package com.seguro.polizas.repository;

import com.seguro.polizas.model.EstadoPoliza;
import com.seguro.polizas.model.Poliza;
import com.seguro.polizas.model.TipoPoliza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Poliza.
 * Spring Data genera automáticamente la implementación de estos métodos
 * basándose en la convención de nombres.
 */
public interface PolizaRepository extends JpaRepository<Poliza, Long> {

    List<Poliza> findByTipoAndEstado(TipoPoliza tipo, EstadoPoliza estado);

    List<Poliza> findByTipo(TipoPoliza tipo);

    List<Poliza> findByEstado(EstadoPoliza estado);
}
