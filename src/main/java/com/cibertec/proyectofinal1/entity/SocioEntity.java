package com.cibertec.proyectofinal1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "socio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class SocioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "documento",nullable = false,length = 15,unique = true)
    private String documento;

    @Column(name = "nombres",nullable = false,length = 120)
    private String nombres;

    @Column(name = "telefono",length = 20)
    private String telefono;

    @Column(name = "activo",nullable = false)
    private Boolean activo;

    @Column(name = "created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
