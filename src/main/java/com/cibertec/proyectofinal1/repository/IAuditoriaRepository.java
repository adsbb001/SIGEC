package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.AuditoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IAuditoriaRepository extends JpaRepository<AuditoriaEntity,Long> {
}
