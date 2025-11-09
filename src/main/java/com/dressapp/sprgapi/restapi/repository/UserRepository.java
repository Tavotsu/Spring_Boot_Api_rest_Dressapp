package com.dressapp.sprgapi.restapi.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dressapp.sprgapi.restapi.model.Usuario;

@Repository
public interface UserRepository extends JpaRepository<Usuario, Integer> {

    List<Usuario> findByNombre(String nombre);

    List<Usuario> findByActivo(Boolean activo);

    List<Usuario> findByRolId(Long rolId); // Corregido aquí

    Optional<Usuario> findByEmail(String email); // Para login más adelante
}
