package com.seguro.polizas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidad que representa un riesgo asociado a una póliza.
 *
 * En pólizas colectivas puede haber múltiples riesgos (uno por inmueble/arrendatario).
 * En pólizas individuales solo existe un riesgo.
 */
@Entity
@Table(name = "riesgos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Riesgo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poliza_id", nullable = false)
    @JsonIgnore
    private Poliza poliza;

    /** Descripción del bien asegurado (ej: "Apartamento 301 - Edificio Central") */
    @Column(nullable = false)
    private String descripcion;

    /** Nombre del arrendatario (asegurado del riesgo) */
    private String arrendatario;

    /** Nombre del arrendador (beneficiario del riesgo) */
    private String arrendador;

    /** Canon mensual específico de este riesgo */
    @Column(precision = 15, scale = 2)
    private BigDecimal canonMensual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRiesgo estado;
}
