package com.cibertec.proyectofinal1.repository;

import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.cibertec.proyectofinal1.enums.Rol;

import java.util.Optional;

@Repository
public interface IUsuarioRepository extends JpaRepository<UsuarioEntity,Integer> {

    Optional<UsuarioEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Integer id);
    long countByRolAndActivoTrue(Rol rol);
}
