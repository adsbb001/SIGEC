package com.cibertec.proyectofinal1.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "secuencia")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SecuenciaEntity {

    @Id
    @Column(name = "nombre", length = 20)
    private String nombre;

    @Column(name = "valor", nullable = false)
    private Long valor;
}