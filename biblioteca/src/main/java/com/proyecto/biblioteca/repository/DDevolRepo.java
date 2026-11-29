package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.DDevolE;
import com.proyecto.biblioteca.model.DDevolId;

public interface DDevolRepo
        extends JpaRepository<DDevolE, DDevolId> {

    // B-14: Obtener detalle de la devolución

    @Query("""
        SELECT d
        FROM DDevolE d
        WHERE d.devolucion.codd = :codd
        ORDER BY d.ejemplar.codinv ASC
        """)
    List<DDevolE> listarDetalle(
            @Param("codd") Integer codd
    );

    // Verificar si existe otra devolución activa
    // para el mismo préstamo y ejemplar

    @Query("""
        SELECT COUNT(d)
        FROM DDevolE d
        WHERE d.devolucion.prestamo.codp = :codp
          AND d.ejemplar.codinv = :codinv
          AND d.devolucion.estado = 1
          AND d.devolucion.codd <> :codd
        """)
    long contarOtrasDevolucionesActivas(
            @Param("codp") Integer codp,
            @Param("codinv") Integer codinv,
            @Param("codd") Integer codd
    );
}