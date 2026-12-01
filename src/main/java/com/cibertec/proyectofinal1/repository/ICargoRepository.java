package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.CargoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICargoRepository extends JpaRepository<CargoEntity,Integer> {
}
