package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.SocioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ISocioRepository extends JpaRepository<SocioEntity,Integer> {
}
