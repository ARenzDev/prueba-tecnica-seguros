package com.seguro.polizas.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una póliza de arrendamiento.
 *
 * - INDIVIDUAL: tomador = asegurado = arrendatario, beneficiario = arrendador. Solo 1 riesgo.
 * - COLECTIVA: orientada a inmobiliarias, puede tener múltiples riesgos.
 *
 * La prima se calcula como: canonMensual × mesesVigencia.
 */
@Entity
@Table(name = "polizas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Poliza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPoliza tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPoliza estado;

    /** Persona o entidad que toma la póliza */
    @Column(nullable = false)
    private String tomador;

    /** Persona asegurada (en individual = arrendatario) */
    @Column(nullable = false)
    private String asegurado;

    /** Beneficiario en caso de siniestro (arrendador) */
    @Column(nullable = false)
    private String beneficiario;

    /** Valor del canon mensual de arrendamiento */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal canonMensual;

    /** Prima = canonMensual × mesesVigencia */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prima;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    @Column(nullable = false)
    private LocalDate fechaFin;

    /** Duración de la vigencia en meses */
    @Column(nullable = false)
    private Integer mesesVigencia;

    @OneToMany(mappedBy = "poliza", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Riesgo> riesgos = new ArrayList<>();
}
