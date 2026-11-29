package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.EjemplarE;

public interface EjemplarRepo
        extends JpaRepository<EjemplarE, Integer> {

    // B-11: Listar ejemplares por texto y estado

    @Query("""
        SELECT e
        FROM EjemplarE e
        WHERE e.texto.codt = :codt
          AND e.estado = :estado
        ORDER BY e.codinv ASC
        """)
    Page<EjemplarE> listarEjemplares(
            @Param("codt") Integer codt,
            @Param("estado") Integer estado,
            Pageable pageable
    );

    // B-11.1: Insertar número de inventario manual

    @Modifying
    @Query(value = """
        INSERT INTO ejemplares
        (
            codinv,
            disponible,
            estado,
            codt,
            per_resp,
            per_anula
        )
        VALUES
        (
            :codinv,
            1,
            1,
            :codt,
            :login,
            NULL
        )
        """, nativeQuery = true)
    int insertarEjemplar(
            @Param("codinv") Integer codinv,
            @Param("codt") Integer codt,
            @Param("login") String login
    );

    // B-11.2: Modificar clave primaria

    @Modifying(
        flushAutomatically = true,
        clearAutomatically = true
    )
    @Query(value = """
        UPDATE ejemplares
        SET codinv = :nuevo
        WHERE codinv = :anterior
          AND estado = 1
        """, nativeQuery = true)
    int modificarNumeroInventario(
            @Param("anterior") Integer anterior,
            @Param("nuevo") Integer nuevo
    );

    // B-11.3: Baja lógica

    @Modifying(
        flushAutomatically = true,
        clearAutomatically = true
    )
    @Query(value = """
        UPDATE ejemplares
        SET estado = 0,
            per_anula = :login
        WHERE codinv = :codinv
          AND estado = 1
          AND disponible = 1
        """, nativeQuery = true)
    int darDeBaja(
            @Param("codinv") Integer codinv,
            @Param("login") String login
    );

    // B-11.4: Habilitar ejemplar

    @Modifying(
        flushAutomatically = true,
        clearAutomatically = true
    )
    @Query(value = """
        UPDATE ejemplares
        SET estado = 1,
            per_anula = NULL
        WHERE codinv = :codinv
          AND estado = 0
        """, nativeQuery = true)


    int habilitarEjemplar(
            @Param("codinv") Integer codinv
    );

    // B-12.1: Listar ejemplares disponibles

    @Query("""
        SELECT e
        FROM EjemplarE e
        WHERE e.estado = 1
          AND e.disponible = 1
          AND e.texto.estado = 1
        ORDER BY e.texto.titulo ASC,
                 e.codinv ASC
        """)
    List<EjemplarE> listarEjemplaresDisponibles();

    // B-12: Bloquear ejemplar durante la transacción

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e
        FROM EjemplarE e
        WHERE e.codinv = :codinv
        """)
    Optional<EjemplarE> buscarParaActualizar(
            @Param("codinv") Integer codinv
    );
}