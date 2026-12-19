package com.proyecto.biblioteca.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.MPrestamoE;

public interface MPrestamoRepo
        extends JpaRepository<MPrestamoE, Integer> {
	
    // 8.2: Listar préstamos personales del usuario

    @Query("""
        SELECT m
        FROM MPrestamoE m
        WHERE m.estudiante.codper = :codper
          AND m.estado = 1
        ORDER BY m.fecha DESC, m.codp DESC
        """)
    List<MPrestamoE> listarMisPrestamos(
            @Param("codper") Integer codper
    );

    // B-12: Listar préstamos con filtros y paginación

    @Query("""
        SELECT m
        FROM MPrestamoE m, PersonaE p
        WHERE m.estudiante.codper = p.codper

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

        ORDER BY m.fecha DESC, m.codp DESC
        """)
    Page<MPrestamoE> listarPrestamos(
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("estudiante") String estudiante,
            @Param("estado") Integer estado,
            Pageable pageable
    );

    // Bloquear préstamo durante su anulación

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m
        FROM MPrestamoE m
        WHERE m.codp = :codp
        """)
    Optional<MPrestamoE> buscarParaActualizar(
            @Param("codp") Integer codp
    );

    // Verificar si existen devoluciones registradas

    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM mdevol
            WHERE codp = :codp
        )
        """, nativeQuery = true)
    boolean tieneDevoluciones(
            @Param("codp") Integer codp
    );
    
 // B-13: Listar préstamos para devoluciones

    @Query("""
        SELECT m
        FROM MPrestamoE m, PersonaE p
        WHERE m.estudiante.codper = p.codper

          AND m.estado = 1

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

          AND EXISTS (
              SELECT d
              FROM DPrestamoE d
              WHERE d.prestamo.codp = m.codp
                AND d.estado = :estadoDetalle
                AND (
                    CAST(:codinv AS Integer) IS NULL
                    OR d.ejemplar.codinv = :codinv
                )
          )

        ORDER BY m.fecha DESC, m.codp DESC
        """)
    Page<MPrestamoE> listarParaDevoluciones(
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta,
            @Param("estudiante") String estudiante,
            @Param("codinv") Integer codinv,
            @Param("estadoDetalle") Integer estadoDetalle,
            Pageable pageable
    );
}