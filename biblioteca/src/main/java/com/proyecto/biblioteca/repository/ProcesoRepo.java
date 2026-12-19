
package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.ProcesoE;

public interface ProcesoRepo
        extends JpaRepository<ProcesoE, Integer> {

    // METODO EXISTENTE

    List<ProcesoE> findByEstado(Integer estado);

    // B-17: LISTAR PROCESOS PARA ASIGNACION

    @Query("""
        SELECT p
        FROM ProcesoE p
        WHERE p.estado = 1

        AND LOWER(p.nombre) LIKE
            LOWER(CONCAT('%', :filtro, '%'))

        AND (
            :tipo = 2

            OR (
                :tipo = 1
                AND EXISTS (
                    SELECT mp
                    FROM MeProE mp
                    WHERE mp.codm = :codm
                    AND mp.codp = p.codp
                )
            )

            OR (
                :tipo = 0
                AND NOT EXISTS (
                    SELECT mp
                    FROM MeProE mp
                    WHERE mp.codm = :codm
                    AND mp.codp = p.codp
                )
            )
        )

        ORDER BY p.nombre ASC, p.codp ASC
        """)
    Page<ProcesoE> listarParaAsignacion(
            @Param("codm") Integer codm,
            @Param("filtro") String filtro,
            @Param("tipo") Integer tipo,
            Pageable pageable);
}