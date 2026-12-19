package com.proyecto.biblioteca.service;

import java.time.LocalDate;
import java.util.List;

import com.proyecto.biblioteca.model.Dto.request.DevolucionRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;

import com.proyecto.biblioteca.model.Dto.response.DevolucionResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionPaginaDTO;

public interface IDevolucionService {

    // B-13: Listar préstamos

    PrestamoPaginaDTO listarPrestamos(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer codinv,
            Integer estadoDetalle,
            Integer pagina
    );

    // B-13: Obtener detalle del préstamo

    List<PrestamoDetalleDTO> obtenerDetallePrestamo(
            Integer codp
    );

    // B-13: Registrar devolución

    DevolucionResponseDTO registrarDevolucion(
            DevolucionRequestDTO datos,
            String login
    );

    // B-14: Listar devoluciones

    DevolucionPaginaDTO listarDevoluciones(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer estado,
            Integer pagina
    );

    // B-14: Obtener detalle de devolución

    List<DevolucionDetalleDTO> obtenerDetalleDevolucion(
            Integer codd
    );

    // B-14: Anular devolución

    void anularDevolucion(
            Integer codd,
            String login
    );
}