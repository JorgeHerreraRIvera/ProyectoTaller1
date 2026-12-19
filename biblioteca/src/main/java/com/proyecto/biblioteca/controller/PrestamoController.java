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

import com.proyecto.biblioteca.model.Dto.request.PrestamoRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EstudiantePrestamoDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarDisponibleDTO;

import com.proyecto.biblioteca.service.IPrestamoService;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final IPrestamoService prestamoService;

    public PrestamoController(
            IPrestamoService prestamoService) {

        this.prestamoService = prestamoService;
    }

    // ==========================================
    // 8.2: LISTAR MIS PRESTAMOS
    // ==========================================

    @GetMapping("/mis-prestamos")
    public ResponseEntity<List<PrestamoResponseDTO>>
            listarMisPrestamos(

            Authentication authentication) {

        String login = authentication.getName();

        return ResponseEntity.ok(
                prestamoService.listarMisPrestamos(login)
        );
    }
    
    // ==========================================
    // B-12: LISTAR PRESTAMOS
    // ==========================================

    @GetMapping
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
                    name = "estado",
                    required = false)
            Integer estado,

            @RequestParam(
                    name = "pagina",
                    defaultValue = "0")
            Integer pagina) {

        return ResponseEntity.ok(
                prestamoService.listarPrestamos(
                        desde,
                        hasta,
                        estudiante,
                        estado,
                        pagina
                )
        );
    }

    // ==========================================
    // B-12: OBTENER PRESTAMO COMPLETO
    // ==========================================

    @GetMapping("/{codp}")
    public ResponseEntity<PrestamoResponseDTO>
            obtenerPrestamo(

            @PathVariable("codp") Integer codp) {

        return ResponseEntity.ok(
                prestamoService.obtenerPrestamo(codp)
        );
    }

    // ==========================================
    // B-12: OBTENER DETALLE
    // ==========================================

    @GetMapping("/{codp}/detalle")
    public ResponseEntity<List<PrestamoDetalleDTO>>
            obtenerDetalle(

            @PathVariable("codp") Integer codp) {

        return ResponseEntity.ok(
                prestamoService.obtenerDetalle(codp)
        );
    }

    // ==========================================
    // B-12.1: LISTAR ESTUDIANTES
    // ==========================================

    @GetMapping("/estudiantes")
    public ResponseEntity<List<EstudiantePrestamoDTO>>
            listarEstudiantes() {

        return ResponseEntity.ok(
                prestamoService.listarEstudiantes()
        );
    }

    // ==========================================
    // B-12.1: EJEMPLARES DISPONIBLES
    // ==========================================

    @GetMapping("/ejemplares-disponibles")
    public ResponseEntity<List<EjemplarDisponibleDTO>>
            listarEjemplaresDisponibles() {

        return ResponseEntity.ok(
                prestamoService
                        .listarEjemplaresDisponibles()
        );
    }

    // ==========================================
    // B-12.1: ADICIONAR NUEVO PRESTAMO
    // ==========================================

    @PostMapping
    public ResponseEntity<Map<String, Object>>
            adicionarPrestamo(

            @RequestBody PrestamoRequestDTO datos,

            Authentication authentication) {

        String login = authentication.getName();

        PrestamoResponseDTO prestamo =
                prestamoService.adicionarPrestamo(
                        datos,
                        login
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                    Map.of(
                        "mensaje",
                        "Préstamo registrado correctamente. (mensajeDelBACK)",
                        "prestamo",
                        prestamo
                    )
                );
    }

    // ==========================================
    // B-12.2: ELIMINAR PRESTAMO
    // ==========================================

    @DeleteMapping("/{codp}")
    public ResponseEntity<Map<String, String>>
            eliminarPrestamo(

            @PathVariable("codp") Integer codp) {

        prestamoService.eliminarPrestamo(codp);

        return ResponseEntity.ok(
                Map.of(
                    "mensaje",
                    "Préstamo dado de baja correctamente. (mensajeDelBACK)"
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