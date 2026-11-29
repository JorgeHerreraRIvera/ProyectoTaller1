package com.proyecto.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.TextoE;

public interface TextoRepo extends JpaRepository<TextoE, Integer> {

    @Query("""
        SELECT t
        FROM TextoE t
        WHERE (:estado IS NULL OR t.estado = :estado)
        AND (:coda IS NULL OR t.area.coda = :coda)
        AND (:code IS NULL OR t.editorial.code = :code)
        AND (
            :codtipo IS NULL
            OR EXISTS (
                SELECT tt.id
                FROM TipoTexE tt
                WHERE tt.texto.codt = t.codt
                AND tt.tipo.codtipo = :codtipo
            )
        )
        AND (
            :filtro = ''
            OR LOWER(t.titulo) LIKE
                CONCAT('%', LOWER(:filtro), '%')
            OR EXISTS (
                SELECT e.id
                FROM EscribenE e
                WHERE e.texto.codt = t.codt
                AND LOWER(
                    CONCAT(
                        e.autor.nombre, ' ',
                        COALESCE(e.autor.ap, ''), ' ',
                        COALESCE(e.autor.am, '')
                    )
                ) LIKE CONCAT('%', LOWER(:filtro), '%')
            )
        )
        ORDER BY t.titulo ASC, t.codt ASC
        """)
    Page<TextoE> listarTextos(
            @Param("filtro") String filtro,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("codtipo") Integer codtipo,
            @Param("estado") Integer estado,
            Pageable pageable
    );
}