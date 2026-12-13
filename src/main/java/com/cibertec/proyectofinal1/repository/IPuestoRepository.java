package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.PuestoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface IPuestoRepository extends JpaRepository<PuestoEntity,Integer> {
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, Integer id);
    long countBySocioId(Integer socioId);
    List<PuestoEntity> findByActivoTrue();
    List<PuestoEntity> findBySeccionAndActivoTrue(String seccion);
    List<PuestoEntity> findBySocio_IdAndActivoTrue(Integer socioId);

    // ── Original: 1 argumento, devuelve List (lo usa buscar()) ──
    @Query("SELECT p FROM PuestoEntity p LEFT JOIN p.socio s WHERE " +
            "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(p.seccion) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(s.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "(p.socio IS NULL AND LOWER('asociacion') LIKE LOWER(CONCAT('%', :texto, '%')))")
    List<PuestoEntity> buscarPorTexto(@Param("texto") String texto);

    @Query("SELECT p FROM PuestoEntity p LEFT JOIN p.socio s WHERE " +
            "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(p.seccion) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "LOWER(s.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
            "(p.socio IS NULL AND LOWER('asociacion') LIKE LOWER(CONCAT('%', :texto, '%')))")
    Page<PuestoEntity> buscarPorTexto(@Param("texto") String texto, Pageable pageable);
}
