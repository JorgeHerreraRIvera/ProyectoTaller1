package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.DPrestamoE;
import com.proyecto.biblioteca.model.DPrestamoId;

public interface DPrestamoRepo
        extends JpaRepository<DPrestamoE, DPrestamoId> {

    // B-12: Obtener detalle del préstamo

    @Query("""
        SELECT d
        FROM DPrestamoE d
        WHERE d.prestamo.codp = :codp
        ORDER BY d.ejemplar.codinv ASC
        """)
    List<DPrestamoE> listarDetalle(
            @Param("codp") Integer codp
    );

    // Obtener ejemplares pendientes de devolución

    @Query("""
        SELECT d
        FROM DPrestamoE d
        WHERE d.prestamo.codp = :codp
          AND d.estado = 1
        ORDER BY d.ejemplar.codinv ASC
        """)
    List<DPrestamoE> listarDetallePrestado(
            @Param("codp") Integer codp
    );
    
 // B-13: Listar detalle por estado

    @Query("""
        SELECT d
        FROM DPrestamoE d
        WHERE d.prestamo.codp = :codp
          AND d.estado = :estado
        ORDER BY d.ejemplar.codinv ASC
        """)
    List<DPrestamoE> listarDetallePorEstado(
            @Param("codp") Integer codp,
            @Param("estado") Integer estado
    );

    // B-14: Verificar otros préstamos activos
    // que tengan ocupado el mismo ejemplar

    @Query("""
        SELECT COUNT(d)
        FROM DPrestamoE d
        WHERE d.ejemplar.codinv = :codinv
          AND d.prestamo.estado = 1
          AND d.estado = 1
          AND d.prestamo.codp <> :codp
        """)
    long contarOtrosPrestamosPendientes(
            @Param("codinv") Integer codinv,
            @Param("codp") Integer codp
    );
}