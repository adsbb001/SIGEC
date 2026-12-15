package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.SocioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ISocioRepository extends JpaRepository<SocioEntity,Integer> {
    boolean existsByDocumento(String documento);
    boolean existsByDocumentoAndIdNot(String documento, Integer id);
    List<SocioEntity> findByNombresContainingIgnoreCaseOrDocumentoContainingIgnoreCase(
            String nombres, String documento);
}
