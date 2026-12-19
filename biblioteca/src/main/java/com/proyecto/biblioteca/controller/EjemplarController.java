package com.proyecto.biblioteca.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.Dto.request.EjemplarRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarResponseDTO;

import com.proyecto.biblioteca.service.IEjemplarService;

@RestController
@RequestMapping("/api/ejemplares")
public class EjemplarController {

    private final IEjemplarService ejemplarService;

    public EjemplarController(
            IEjemplarService ejemplarService) {

        this.ejemplarService = ejemplarService;
    }

    // ==========================================
    // B-11: LISTAR EJEMPLARES
    // ==========================================

    @GetMapping
    public ResponseEntity<EjemplarPaginaDTO>
            listarEjemplares(

            @RequestParam("codt")
            Integer codt,

            @RequestParam(
                name = "estado",
                defaultValue = "1"
            )
            Integer estado,

            @RequestParam(
                name = "pagina",
                defaultValue = "0"
            )
            Integer pagina) {

        return ResponseEntity.ok(

            ejemplarService.listarEjemplares(
                codt,
                estado,
                pagina
            )
        );
    }

    // ==========================================
    // OBTENER EJEMPLAR
    // ==========================================

    @GetMapping("/{codinv}")
    public ResponseEntity<EjemplarResponseDTO>
            obtenerEjemplar(

            @PathVariable("codinv")
            Integer codinv) {

        return ResponseEntity.ok(

            ejemplarService.obtenerEjemplar(
                codinv
            )
        );
    }

    // ==========================================
    // B-11.1: ADICIONAR EJEMPLAR
    // ==========================================

	 // ==========================================
	 // B-11.1: ADICIONAR EJEMPLAR
	 // ==========================================
	
	 @PostMapping
	 public ResponseEntity<Map<String, Object>>
	         adicionarEjemplar(
	
	         @RequestBody
	         EjemplarRequestDTO datos,
	
	         Authentication authentication) {
	
	     EjemplarResponseDTO ejemplar =
	             ejemplarService.adicionarEjemplar(
	                 datos,
	                 authentication.getName()
	             );
	
	     return ResponseEntity
	             .status(HttpStatus.CREATED)
	             .body(
	                 Map.of(
	                     "mensaje",
	                     "Ejemplar registrado correctamente. (mensajeDelBACK)",
	                     "ejemplar",
	                     ejemplar
	                 )
	             );
	 }

	// ==========================================
	// B-11.2: MODIFICAR EJEMPLAR
	// ==========================================

	@PutMapping("/{codinv}")
	public ResponseEntity<Map<String, Object>>
	        modificarEjemplar(

	        @PathVariable("codinv")
	        Integer codinv,

	        @RequestBody
	        EjemplarRequestDTO datos) {

	    EjemplarResponseDTO ejemplar =
	            ejemplarService.modificarEjemplar(
	                codinv,
	                datos
	            );

	    return ResponseEntity.ok(
	        Map.of(
	            "mensaje",
	            "Ejemplar modificado correctamente. (mensajeDelBACK)",
	            "ejemplar",
	            ejemplar
	        )
	    );
	}

    // ==========================================
    // B-11.3: ELIMINAR EJEMPLAR
    // ==========================================

    @DeleteMapping("/{codinv}")
    public ResponseEntity<Map<String, String>>
            eliminarEjemplar(

            @PathVariable("codinv")
            Integer codinv,

            Authentication authentication) {

        ejemplarService.eliminarEjemplar(
            codinv,
            authentication.getName()
        );

        return ResponseEntity.ok(

            Map.of(
                "mensaje",
                "Ejemplar dado de baja correctamente. (mensajeDelBACK)"
            )
        );
    }

    // ==========================================
    // B-11.4: HABILITAR EJEMPLAR
    // ==========================================

    @PutMapping("/{codinv}/habilitar")
    public ResponseEntity<Map<String, String>>
            habilitarEjemplar(

            @PathVariable("codinv")
            Integer codinv) {

        ejemplarService.habilitarEjemplar(
            codinv
        );

        return ResponseEntity.ok(

            Map.of(
                "mensaje",
                "Ejemplar habilitado correctamente. (mensajeDelBACK)"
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