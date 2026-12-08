package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.SecuenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ISecuenciaRepository extends JpaRepository<SecuenciaEntity, String> {

    @Modifying
    @Query(value = "UPDATE secuencia SET valor = LAST_INSERT_ID(valor + 1) WHERE nombre = :nombre",
            nativeQuery = true)
    void incrementar(@Param("nombre") String nombre);

    @Query(value = "SELECT LAST_INSERT_ID()", nativeQuery = true)
    Long ultimoValor();
}