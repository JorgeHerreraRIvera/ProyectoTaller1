
package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.proyecto.biblioteca.model.UsuarioE;

public interface UsuarioRepo extends JpaRepository<UsuarioE, String> {

    Optional<UsuarioE> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByCodper(Integer codper);

    // B-4.5 Consultar personas que ya tienen cuenta
    @Query("SELECT u.codper FROM UsuarioE u")
    List<Integer> obtenerCodigosPersonasConAcceso();

    Optional<UsuarioE> findByCodper(Integer codper);
}
