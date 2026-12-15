package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.CargoEntity;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ICargoRepository extends JpaRepository<CargoEntity,Integer> {

    @Query("SELECT COALESCE(SUM(c.monto), 0) FROM CargoEntity c " +
            "WHERE c.puesto.socio.id = :socioId AND c.estado = :estado")
    BigDecimal sumMontoBySocioIdAndEstado(@Param("socioId") Integer socioId,
                                          @Param("estado") EstadoCargo estado);

    boolean existsByPuesto_IdAndConcepto_IdAndPeriodoAndEstadoNot(Integer puestoId, Integer conceptoId,
                                                                  String periodo, EstadoCargo estado);

    long countByLote_IdAndEstado(Integer loteId, EstadoCargo estado);

    @Query("""
            select c.puesto.id
            from CargoEntity c
            where c.concepto.id = :conceptoId
              and c.periodo = :periodo
              and c.estado <> :estado
            """)
    List<Integer> idsPuestoConCargoVigente(@Param("conceptoId") Integer conceptoId,
                                           @Param("periodo") String periodo,
                                           @Param("estado") EstadoCargo estado);

    @Query("""
            select c
            from CargoEntity c
            join fetch c.puesto
            join fetch c.concepto
            left join fetch c.socio
            where (:estado is null or c.estado = :estado)
              and (:periodo is null or c.periodo = :periodo)
              and (:puestoId is null or c.puesto.id = :puestoId)
              and (:socioId is null or c.socio.id = :socioId)
              and (:conceptoId is null or c.concepto.id = :conceptoId)
            order by c.id desc
            """)
    List<CargoEntity> buscar(@Param("estado") EstadoCargo estado,
                             @Param("periodo") String periodo,
                             @Param("puestoId") Integer puestoId,
                             @Param("socioId") Integer socioId,
                             @Param("conceptoId") Integer conceptoId);

    @Modifying(flushAutomatically = true)
    @Query("""
            update CargoEntity c
            set c.estado = :nuevo,
                c.anuladoAt = :ahora,
                c.anuladoPor = :usuario,
                c.motivoAnulacion = :motivo
            where c.lote.id = :loteId
              and c.estado = :actual
            """)
    int anularPendientesDelLote(@Param("loteId") Integer loteId,
                                @Param("actual") EstadoCargo actual,
                                @Param("nuevo") EstadoCargo nuevo,
                                @Param("ahora") LocalDateTime ahora,
                                @Param("usuario") UsuarioEntity usuario,
                                @Param("motivo") String motivo);

    @Query("SELECT COALESCE(SUM(c.monto), 0) FROM CargoEntity c " +
            "WHERE c.puesto.id = :puestoId AND c.estado = :estado")
    BigDecimal sumMontoByPuestoIdAndEstado(@Param("puestoId") Integer puestoId,
                                           @Param("estado") EstadoCargo estado);


    @Query(value = """
            select c
            from CargoEntity c
            join fetch c.puesto
            join fetch c.concepto
            left join fetch c.socio
            where (:estado is null or c.estado = :estado)
              and (:periodo is null or c.periodo = :periodo)
              and (:puestoId is null or c.puesto.id = :puestoId)
              and (:socioId is null or c.socio.id = :socioId)
              and (:conceptoId is null or c.concepto.id = :conceptoId)
            """,
            countQuery = """
            select count(c)
            from CargoEntity c
            where (:estado is null or c.estado = :estado)
              and (:periodo is null or c.periodo = :periodo)
              and (:puestoId is null or c.puesto.id = :puestoId)
              and (:socioId is null or c.socio.id = :socioId)
              and (:conceptoId is null or c.concepto.id = :conceptoId)
            """)
    Page<CargoEntity> buscarPaginado(@Param("estado") EstadoCargo estado,
                                     @Param("periodo") String periodo,
                                     @Param("puestoId") Integer puestoId,
                                     @Param("socioId") Integer socioId,
                                     @Param("conceptoId") Integer conceptoId,
                                     Pageable pageable);


}