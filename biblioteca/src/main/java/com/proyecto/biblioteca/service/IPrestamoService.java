package com.proyecto.biblioteca.service;

import java.time.LocalDate;
import java.util.List;

import com.proyecto.biblioteca.model.Dto.request.PrestamoRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EstudiantePrestamoDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarDisponibleDTO;

public interface IPrestamoService {
	
    // 8.2: Listar préstamos personales

    List<PrestamoResponseDTO> listarMisPrestamos(
            String login
    );

    // B-12: Listar préstamos

    PrestamoPaginaDTO listarPrestamos(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer estado,
            Integer pagina
    );

    // B-12: Obtener préstamo completo

    PrestamoResponseDTO obtenerPrestamo(
            Integer codp
    );

    // B-12: Obtener detalle del préstamo

    List<PrestamoDetalleDTO> obtenerDetalle(
            Integer codp
    );

    // B-12.1: Listar estudiantes activos

    List<EstudiantePrestamoDTO> listarEstudiantes();

    // B-12.1: Listar ejemplares disponibles

    List<EjemplarDisponibleDTO>
            listarEjemplaresDisponibles();

    // B-12.1: Adicionar nuevo préstamo

    PrestamoResponseDTO adicionarPrestamo(
            PrestamoRequestDTO datos,
            String login
    );

    // B-12.2: Eliminar préstamo lógicamente

    void eliminarPrestamo(
            Integer codp
    );
}