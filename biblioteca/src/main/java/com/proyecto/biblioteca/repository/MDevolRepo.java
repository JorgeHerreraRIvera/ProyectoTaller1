package com.proyecto.biblioteca.repository;

import java.time.LocalDate;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.MDevolE;

public interface MDevolRepo
        extends JpaRepository<MDevolE, Integer> {

    // B-14: Listar devoluciones con filtros

    @Query("""
        SELECT m
        FROM MDevolE m, PersonaE p
        WHERE m.prestamo.estudiante.codper = p.codper

          AND (CAST(:estado AS Integer) IS NULL
               OR m.estado = :estado)

          AND (CAST(:desde AS date) IS NULL
               OR m.fecha >= :desde)

          AND (CAST(:hasta AS date) IS NULL
               OR m.fecha <= :hasta)

          AND (
              CAST(:estudiante AS String) IS NULL
              OR LOWER(
                  CONCAT(
                      CONCAT(
                          CONCAT(
                              CONCAT(p.nombre, ' '),
                              COALESCE(p.ap, '')
                          ),
                          ' '
                      ),
                      COALESCE(p.am, '')
                  )
              ) LIKE LOWER(
                  CONCAT(
                      '%',
                      CAST(:estudiante AS String),
                      '%'
                  )
              )
          )

        ORDER BY m.fecha DESC, m.codd DESC
        """)
    Page<MDevolE> listarDevoluciones(
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("estudiante") String estudiante,
            @Param("estado") Integer estado,
            Pageable pageable
    );

    // B-14: Bloquear devolución durante su anulación

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m
        FROM MDevolE m
        WHERE m.codd = :codd
        """)
    Optional<MDevolE> buscarParaActualizar(
            @Param("codd") Integer codd
    );
}