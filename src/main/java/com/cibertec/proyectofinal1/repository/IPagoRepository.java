package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.PagoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IPagoRepository extends JpaRepository<PagoEntity,Integer> {
    List<PagoEntity> findByFecha(LocalDate fecha);

}
