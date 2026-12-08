package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.ConceptoCobroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IConceptoCobroRepository extends JpaRepository<ConceptoCobroEntity,Integer> {
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdNot(String nombre, Integer id);
    List<ConceptoCobroEntity> findByActivoTrue();
}