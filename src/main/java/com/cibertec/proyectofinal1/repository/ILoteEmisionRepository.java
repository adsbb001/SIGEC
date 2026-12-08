package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.LoteEmisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ILoteEmisionRepository extends JpaRepository<LoteEmisionEntity,Integer> {

    @Query("""
            select l
            from LoteEmisionEntity l
            join fetch l.concepto
            join fetch l.usuario
            left join fetch l.socio
            order by l.id desc
            """)
    List<LoteEmisionEntity> listarConDetalle();
}