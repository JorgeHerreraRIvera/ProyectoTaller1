
package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.MenuE;

public interface MenuRepo
        extends JpaRepository<MenuE, Integer> {

    // METODO EXISTENTE

    List<MenuE> findByEstado(Integer estado);

    // B-16: LISTAR MENUS

    @Query("""
        SELECT m
        FROM MenuE m
        WHERE
            (
                CAST(:estado AS Integer) IS NULL
                OR m.estado = :estado
            )
        AND LOWER(m.nombre) LIKE
            LOWER(CONCAT('%', :filtro, '%'))
        ORDER BY m.nombre ASC, m.codm ASC
        """)
    Page<MenuE> listarMenus(
            @Param("filtro") String filtro,
            @Param("estado") Integer estado,
            Pageable pageable);

    // VALIDAR DUPLICADOS

    @Query("""
        SELECT COUNT(m)
        FROM MenuE m
        WHERE LOWER(TRIM(m.nombre)) =
              LOWER(TRIM(:nombre))
        """)
    long contarNombre(
            @Param("nombre") String nombre);

    @Query("""
        SELECT COUNT(m)
        FROM MenuE m
        WHERE LOWER(TRIM(m.nombre)) =
              LOWER(TRIM(:nombre))
        AND m.codm <> :codm
        """)
    long contarOtroNombre(
            @Param("nombre") String nombre,
            @Param("codm") Integer codm);

    // BLOQUEO PARA MODIFICACIONES Y ASIGNACIONES

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m
        FROM MenuE m
        WHERE m.codm = :codm
        """)
    Optional<MenuE> buscarParaActualizar(
            @Param("codm") Integer codm);
}