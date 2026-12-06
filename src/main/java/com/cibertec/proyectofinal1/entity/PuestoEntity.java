package com.cibertec.proyectofinal1.entity;

import com.cibertec.proyectofinal1.enums.TipoDueno;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "puesto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class PuestoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "codigo", nullable = false, length = 10, unique = true)
    private String codigo;

    @Column(name = "seccion", nullable = false, length = 60)
    private String seccion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_dueno", nullable = false, length = 12)
    private TipoDueno tipoDueno;

    // Un puesto pertenece a un socio. Es LAZY porque no siempre necesitamos el socio.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "socio_id")
    @JsonIgnore
    private SocioEntity socio;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}