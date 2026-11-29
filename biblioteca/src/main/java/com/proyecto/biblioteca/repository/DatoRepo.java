package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.proyecto.biblioteca.model.DatoE;

public interface DatoRepo
        extends JpaRepository<DatoE, Integer> {

    Optional<DatoE> findByCodper(Integer codper);

    // B-12.1: Listar estudiantes activos

    @Query("""
        SELECT d
        FROM DatoE d, PersonaE p
        WHERE d.codper = p.codper
          AND p.estado = 1
          AND p.tipoper = 'A'
        ORDER BY p.ap ASC,
                 p.am ASC,
                 p.nombre ASC
        """)
    List<DatoE> listarEstudiantesActivos();
}