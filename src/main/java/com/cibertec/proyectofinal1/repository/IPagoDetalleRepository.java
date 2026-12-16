package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.PagoDetalleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPagoDetalleRepository extends JpaRepository<PagoDetalleEntity,Integer> {
    List<PagoDetalleEntity> findByPagoId(Integer pagoId);

    List<PagoDetalleEntity> findByCargo_Socio_Id(Integer socioId);
}
