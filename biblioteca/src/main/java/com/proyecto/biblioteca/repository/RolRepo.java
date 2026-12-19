
package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.RolE;

public interface RolRepo
        extends JpaRepository<RolE, Integer> {

    // METODO EXISTENTE

    List<RolE> findByEstado(Integer estado);

    // B-15: LISTAR, FILTRAR Y PAGINAR

    @Query("""
        SELECT r
        FROM RolE r
        WHERE
            (
                CAST(:estado AS Integer) IS NULL
                OR r.estado = :estado
            )
        AND
            (
                LOWER(r.nombre) LIKE
                LOWER(CONCAT('%', :filtro, '%'))
            )
        ORDER BY r.nombre ASC, r.codr ASC
        """)
    Page<RolE> listarRoles(
            @Param("filtro") String filtro,
            @Param("estado") Integer estado,
            Pageable pageable);

    // VALIDAR NOMBRE DUPLICADO AL ADICIONAR

    @Query("""
        SELECT COUNT(r)
        FROM RolE r
        WHERE LOWER(TRIM(r.nombre)) =
              LOWER(TRIM(:nombre))
        """)
    long contarNombre(
            @Param("nombre") String nombre);

    // VALIDAR NOMBRE DUPLICADO AL MODIFICAR

    @Query("""
        SELECT COUNT(r)
        FROM RolE r
        WHERE LOWER(TRIM(r.nombre)) =
              LOWER(TRIM(:nombre))
        AND r.codr <> :codr
        """)
    long contarOtroNombre(
            @Param("nombre") String nombre,
            @Param("codr") Integer codr);
}
