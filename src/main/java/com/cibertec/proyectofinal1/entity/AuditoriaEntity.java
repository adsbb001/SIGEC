package com.cibertec.proyectofinal1.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // BIGINT en la base

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private UsuarioEntity usuario;

    @Column(name = "entidad", nullable = false, length = 40)
    private String entidad;

    @Column(name = "entidad_id")
    private Integer entidadId;

    @Column(name = "accion", nullable = false, length = 20)
    private String accion;

    @Column(name = "detalle", length = 500)
    private String detalle;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}