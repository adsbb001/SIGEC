package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.PuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPuestoRepository extends JpaRepository<PuestoEntity,Integer> {
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Integer id);
    long countBySocioId(Integer socioId);
    List<PuestoEntity> findByActivoTrue();
    List<PuestoEntity> findBySeccionAndActivoTrue(String seccion);
    List<PuestoEntity> findBySocio_IdAndActivoTrue(Integer socioId);
}
