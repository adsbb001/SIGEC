package com.cibertec.proyectofinal1.entity;

import com.cibertec.proyectofinal1.enums.EstadoLote;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "lote_emision")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteEmisionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concepto_id", nullable = false)
    private ConceptoCobroEntity concepto;

    @Column(name = "periodo", nullable = false, length = 7)
    private String periodo;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    // TODOS, SECCION o SOCIO
    @Column(name = "alcance", nullable = false, length = 10)
    private String alcance;

    @Column(name = "seccion", length = 60)
    private String seccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "socio_id")
    private SocioEntity socio;

    @Column(name = "creados", nullable = false)
    private Integer creados;

    @Column(name = "omitidos", nullable = false)
    private Integer omitidos;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 10)
    private EstadoLote estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioEntity usuario;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "anulado_at")
    private LocalDateTime anuladoAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "anulado_por")
    private UsuarioEntity anuladoPor;
}