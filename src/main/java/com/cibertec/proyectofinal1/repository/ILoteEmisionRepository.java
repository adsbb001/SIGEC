package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.LoteEmisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ILoteEmisionRepository extends JpaRepository<LoteEmisionEntity,Integer> {
}
