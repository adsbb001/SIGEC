package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.ConceptoCobroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IConceptoCobroRepository extends JpaRepository<ConceptoCobroEntity,Integer> {
}
