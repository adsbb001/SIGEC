package com.cibertec.proyectofinal1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "concepto_cobro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConceptoCobroEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre",nullable = false,length = 60)
    private String nombre;

    @Column(name = "descripcion",length = 200)
    private String descripcion;

    @Column(name = "monto_sugerido",nullable = false,precision = 12,scale = 2)
    private BigDecimal montoSugerido;

    @Column(name = "activo",nullable = false)
    private Boolean activo;

    @Column(name ="created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
