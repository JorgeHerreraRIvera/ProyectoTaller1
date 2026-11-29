
package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.EditorialE;
import com.proyecto.biblioteca.service.IEditorialService;

@RestController
@RequestMapping("/editoriales")
public class EditorialController {

    private final IEditorialService editorialService;

    public EditorialController(
            IEditorialService editorialService
    ) {
        this.editorialService = editorialService;
    }

    // =====================================
    // B-7: LISTAR EDITORIALES
    // =====================================

    @GetMapping
    public List<EditorialE> listarEditoriales() {
        return editorialService.listarEditoriales();
    }

    // =====================================
    // B-7: BUSCAR POR CÓDIGO
    // =====================================

    @GetMapping("/{code}")
    public EditorialE buscarPorCodigo(
            @PathVariable Integer code
    ) {
        return editorialService.buscarPorCodigo(code);
    }

    // =====   B-7.1: ADICIONAR EDITORIAL

	@PostMapping
	public ResponseEntity<EditorialE> adicionarEditorial(
	        @RequestBody EditorialRequest datos
	) {
	
	    EditorialE editorial =
	            editorialService.adicionarEditorial(
	                datos.nombre()
	            );
	
	    return ResponseEntity
	            .status(HttpStatus.CREATED)
	            .body(editorial);
	}

    // ======    B-7.2: MODIFICAR EDITORIAL

	@PutMapping("/{code}")
	public EditorialE modificarEditorial(
	        @PathVariable Integer code,
	        @RequestBody EditorialRequest datos
	) {
	
	    return editorialService.modificarEditorial(
	            code,
	            datos.nombre()
	    );
	}

    // =====================================
    // B-7: DAR DE BAJA
    // =====================================

    @PutMapping("/{code}/eliminar")
    public EditorialE eliminarEditorial(
            @PathVariable Integer code
    ) {
        return editorialService.eliminarEditorial(code);
    }

    // =====================================
    // B-7: HABILITAR
    // =====================================

    @PutMapping("/{code}/habilitar")
    public EditorialE habilitarEditorial(
            @PathVariable Integer code
    ) {
        return editorialService.habilitarEditorial(code);
    }

    // =====================================
    // MANEJO DE ERRORES
    // =====================================

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> manejarError(
            RuntimeException ex
    ) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                    "mensaje",
                    ex.getMessage()
                ));
    }

    // =====================================
    // DATOS RECIBIDOS DESDE ANGULAR
    // =====================================


	public record EditorialRequest(
	        String nombre
	) {
	}

}
