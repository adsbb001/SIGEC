package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.CargoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

@Repository
public interface ICargoRepository extends JpaRepository<CargoEntity,Integer> {
    @Query("SELECT COALESCE(SUM(c.monto), 0) FROM CargoEntity c " +
            "WHERE c.puesto.socio.id = :socioId AND c.estado = :estado")
    BigDecimal sumMontoBySocioIdAndEstado(@Param("socioId") Integer socioId,
                                          @Param("estado") EstadoCargo estado);
}
