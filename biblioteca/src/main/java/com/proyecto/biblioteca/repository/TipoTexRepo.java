package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.TipoTexE;
import com.proyecto.biblioteca.model.TipoTexId;

public interface TipoTexRepo
        extends JpaRepository<TipoTexE, TipoTexId> {

    // METODOS EXISTENTES

    List<TipoTexE> findByTexto_Codt(Integer codt);

    void deleteByTexto_Codt(Integer codt);

    // ==========================================
    // B-20: BUSQUEDA DE DOCUMENTOS DIGITALES
    // ==========================================

    @Query("""
        SELECT tt
        FROM TipoTexE tt
        WHERE tt.texto.estado = 1
        AND tt.tipo.estado = 1
        AND tt.tipo.sw = 1
        AND tt.docum IS NOT NULL
        AND TRIM(tt.docum) <> ''

        AND (
            :titulo = ''
            OR LOWER(tt.texto.titulo)
                LIKE CONCAT('%', LOWER(:titulo), '%')
        )

        AND (
            :autor = ''
            OR EXISTS (
                SELECT e.id
                FROM EscribenE e
                WHERE e.texto.codt = tt.texto.codt
                AND LOWER(
                    CONCAT(
                        e.autor.nombre, ' ',
                        COALESCE(e.autor.ap, ''), ' ',
                        COALESCE(e.autor.am, '')
                    )
                ) LIKE CONCAT('%', LOWER(:autor), '%')
            )
        )

        AND (
            :coda IS NULL
            OR tt.texto.area.coda = :coda
        )

        AND (
            :code IS NULL
            OR tt.texto.editorial.code = :code
        )

        AND (
            :codtipo IS NULL
            OR tt.tipo.codtipo = :codtipo
        )

        ORDER BY tt.texto.titulo ASC,
                 tt.texto.codt ASC,
                 tt.tipo.codtipo ASC
        """)
    Page<TipoTexE> buscarDigitales(
            @Param("titulo") String titulo,
            @Param("autor") String autor,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("codtipo") Integer codtipo,
            Pageable pageable
    );

    // ==========================================
    // B-20.1: BUSCAR DOCUMENTO PARA VISUALIZAR
    // ==========================================

    @Query("""
        SELECT tt
        FROM TipoTexE tt
        WHERE tt.texto.codt = :codt
        AND tt.tipo.codtipo = :codtipo
        AND tt.texto.estado = 1
        AND tt.tipo.estado = 1
        AND tt.tipo.sw = 1
        AND tt.docum IS NOT NULL
        AND TRIM(tt.docum) <> ''
        """)
    Optional<TipoTexE> buscarDocumentoDigital(
            @Param("codt") Integer codt,
            @Param("codtipo") Integer codtipo
    );

    // ==========================================
    // B-20: OBTENER AUTORES DEL TEXTO
    // ==========================================

    @Query("""
        SELECT TRIM(
            CONCAT(
                e.autor.nombre, ' ',
                COALESCE(e.autor.ap, ''), ' ',
                COALESCE(e.autor.am, '')
            )
        )
        FROM EscribenE e
        WHERE e.texto.codt = :codt
        ORDER BY e.autor.nombre ASC,
                 e.autor.ap ASC,
                 e.autor.am ASC
        """)
    List<String> obtenerAutoresDigital(
            @Param("codt") Integer codt
    );
}