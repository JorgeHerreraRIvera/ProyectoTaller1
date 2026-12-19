package com.proyecto.biblioteca.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.Dto.request.DevolucionRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;

import com.proyecto.biblioteca.model.Dto.response.DevolucionResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionPaginaDTO;

import com.proyecto.biblioteca.service.IDevolucionService;

@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionController {

    private final IDevolucionService devolucionService;

    public DevolucionController(
            IDevolucionService devolucionService) {

        this.devolucionService = devolucionService;
    }

    // ==========================================
    // B-13: LISTAR PRESTAMOS
    // ==========================================

    @GetMapping("/prestamos")
    public ResponseEntity<PrestamoPaginaDTO>
            listarPrestamos(

            @RequestParam(
                    name = "desde",
                    required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam(
                    name = "hasta",
                    required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta,

            @RequestParam(
                    name = "estudiante",
                    required = false)
            String estudiante,

            @RequestParam(
                    name = "codinv",
                    required = false)
            Integer codinv,

            @RequestParam(
                    name = "estadoDetalle",
                    defaultValue = "1")
            Integer estadoDetalle,

            @RequestParam(
                    name = "pagina",
                    defaultValue = "0")
            Integer pagina) {

        return ResponseEntity.ok(
                devolucionService.listarPrestamos(
                        desde,
                        hasta,
                        estudiante,
                        codinv,
                        estadoDetalle,
                        pagina
                )
        );
    }

    // ==========================================
    // B-13: DETALLE DEL PRESTAMO
    // ==========================================

    @GetMapping("/prestamos/{codp}/detalle")
    public ResponseEntity<List<PrestamoDetalleDTO>>
            obtenerDetallePrestamo(

            @PathVariable("codp") Integer codp) {

        return ResponseEntity.ok(
                devolucionService
                        .obtenerDetallePrestamo(codp)
        );
    }

    // ==========================================
    // B-13: REGISTRAR DEVOLUCION
    // ==========================================

    @PostMapping
    public ResponseEntity<Map<String, Object>>
            registrarDevolucion(

            @RequestBody DevolucionRequestDTO datos,

            Authentication authentication) {

        DevolucionResponseDTO devolucion =
                devolucionService.registrarDevolucion(
                        datos,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                    Map.of(
                        "mensaje",
                        "Devolución registrada correctamente. "
                        + "(mensajeDelBACK)",

                        "devolucion",
                        devolucion
                    )
                );
    }

    // ==========================================
    // B-14: LISTAR DEVOLUCIONES
    // ==========================================

    @GetMapping
    public ResponseEntity<DevolucionPaginaDTO>
            listarDevoluciones(

            @RequestParam(
                    name = "desde",
                    required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,

            @RequestParam(
                    name = "hasta",
                    required = false)
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta,

            @RequestParam(
                    name = "estudiante",
                    required = false)
            String estudiante,

            @RequestParam(
                    name = "estado",
                    required = false)
            Integer estado,

            @RequestParam(
                    name = "pagina",
                    defaultValue = "0")
            Integer pagina) {

        return ResponseEntity.ok(
                devolucionService.listarDevoluciones(
                        desde,
                        hasta,
                        estudiante,
                        estado,
                        pagina
                )
        );
    }

    // ==========================================
    // B-14: DETALLE DE DEVOLUCION
    // ==========================================

    @GetMapping("/{codd}/detalle")
    public ResponseEntity<List<DevolucionDetalleDTO>>
            obtenerDetalleDevolucion(

            @PathVariable("codd") Integer codd) {

        return ResponseEntity.ok(
                devolucionService
                        .obtenerDetalleDevolucion(codd)
        );
    }

    // ==========================================
    // B-14: ANULAR DEVOLUCION
    // ==========================================

    @DeleteMapping("/{codd}")
    public ResponseEntity<Map<String, String>>
            anularDevolucion(

            @PathVariable("codd") Integer codd,

            Authentication authentication) {

        devolucionService.anularDevolucion(
                codd,
                authentication.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                    "mensaje",
                    "Devolución anulada correctamente. (mensajeDelBACK)"
                )
        );
    }

    // ==========================================
    // MANEJO DE ERRORES
    // ==========================================

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>>
            manejarError(RuntimeException error) {

        return ResponseEntity
                .badRequest()
                .body(
                    Map.of(
                        "mensaje",
                        error.getMessage()
                    )
                );
    }
}