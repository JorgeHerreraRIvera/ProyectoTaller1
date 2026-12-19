package com.proyecto.biblioteca.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.Dto.request.TextoRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoResponseDTO;

import com.proyecto.biblioteca.service.ITextoService;

@RestController
@RequestMapping("/api/textos")
public class TextoController {

    private final ITextoService textoService;

    public TextoController(ITextoService textoService) {
        this.textoService = textoService;
    }

    // ==========================================
    // B-10. LISTAR TEXTOS
    // ==========================================

    @GetMapping
    public ResponseEntity<TextoPaginaDTO> listarTextos(

            @RequestParam(
                name = "filtro",
                defaultValue = ""
            ) String filtro,

            @RequestParam(
                name = "coda",
                required = false
            ) Integer coda,

            @RequestParam(
                name = "code",
                required = false
            ) Integer code,

            @RequestParam(
                name = "codtipo",
                required = false
            ) Integer codtipo,

            @RequestParam(
                name = "estado",
                required = false
            ) Integer estado,

            @RequestParam(
                name = "pagina",
                defaultValue = "0"
            ) Integer pagina) {

        TextoPaginaDTO resultado =
                textoService.listarTextos(
                        filtro,
                        coda,
                        code,
                        codtipo,
                        estado,
                        pagina
                );

        return ResponseEntity.ok(resultado);
    }

    // ==========================================
    // OBTENER DATOS COMPLETOS DE UN TEXTO
    // ==========================================

    @GetMapping("/{codt}")
    public ResponseEntity<TextoResponseDTO> obtenerTexto(
            @PathVariable("codt") Integer codt) {

        TextoResponseDTO texto =
                textoService.obtenerTexto(codt);

        return ResponseEntity.ok(texto);
    }

    // ==========================================
    // B-10.1. ADICIONAR TEXTO
    // ==========================================

    @PostMapping(
    	    consumes = MediaType.APPLICATION_JSON_VALUE
    	)
    	public ResponseEntity<Map<String, Object>> adicionarTexto(
    	        @RequestBody TextoRequestDTO datos) {

    	    TextoResponseDTO texto =
    	            textoService.adicionarTexto(datos);

    	    return ResponseEntity
    	            .status(HttpStatus.CREATED)
    	            .body(Map.of(
    	                "mensaje",
    	                "Texto adicionado correctamente: "
    	                    + texto.getTitulo()
    	                    + " (mensajeDelBACK)",
    	                "texto",
    	                texto
    	            ));
    	}
    
    @PostMapping(
    	    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    	)
    	public ResponseEntity<Map<String, Object>>
    	        adicionarTextoConDocumento(

    	        @RequestPart("datos")
    	        TextoRequestDTO datos,

    	        @RequestPart(
    	            name = "archivo",
    	            required = false
    	        )
    	        MultipartFile archivo) {

    	    TextoResponseDTO texto =
    	            textoService.adicionarTexto(
    	                    datos,
    	                    archivo
    	            );

    	    return ResponseEntity
    	            .status(HttpStatus.CREATED)
    	            .body(Map.of(
    	                "mensaje",
    	                "Texto adicionado correctamente: "
    	                    + texto.getTitulo()
    	                    + " (mensajeDelBACK)",
    	                "texto",
    	                texto
    	            ));
    	}

	 // ==========================================
	 // B-10.2. MODIFICAR TEXTO
	 // ==========================================
	
    @PutMapping(
    	    value = "/{codt}",
    	    consumes = MediaType.APPLICATION_JSON_VALUE
    	)
    	public ResponseEntity<Map<String, Object>> modificarTexto(

    	        @PathVariable("codt")
    	        Integer codt,

    	        @RequestBody
    	        TextoRequestDTO datos) {

    	    TextoResponseDTO texto =
    	            textoService.modificarTexto(
    	                    codt,
    	                    datos
    	            );

    	    return ResponseEntity.ok(
    	        Map.of(
    	            "mensaje",
    	            "Texto modificado correctamente: "
    	                + texto.getTitulo()
    	                + " (mensajeDelBACK)",
    	            "texto",
    	            texto
    	        )
    	    );
    	}
	
	 // ==========================================
	 // MODIFICAR TEXTO CON DOCUMENTO DIGITAL
	 // ==========================================
	
    @PutMapping(
    	    value = "/{codt}",
    	    consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    	)
    	public ResponseEntity<Map<String, Object>>
    	        modificarTextoConDocumento(

    	        @PathVariable("codt")
    	        Integer codt,

    	        @RequestPart("datos")
    	        TextoRequestDTO datos,

    	        @RequestPart(
    	            name = "archivo",
    	            required = false
    	        )
    	        MultipartFile archivo) {

    	    TextoResponseDTO texto =
    	            textoService.modificarTexto(
    	                    codt,
    	                    datos,
    	                    archivo
    	            );

    	    return ResponseEntity.ok(
    	        Map.of(
    	            "mensaje",
    	            "Texto modificado correctamente: "
    	                + texto.getTitulo()
    	                + " (mensajeDelBACK)",
    	            "texto",
    	            texto
    	        )
    	    );
    	}
	 
    // ==========================================
    // B-10.3. ELIMINAR TEXTO
    // ==========================================

    @DeleteMapping("/{codt}")
    public ResponseEntity<Map<String, String>> eliminarTexto(
            @PathVariable("codt") Integer codt) {

        textoService.eliminarTexto(codt);

        return ResponseEntity.ok(
                Map.of(
                    "mensaje",
                    "Texto dado de baja correctamente."
                )
        );
    }

    // ==========================================
    // B-10.4. HABILITAR TEXTO
    // ==========================================

    @PutMapping("/{codt}/habilitar")
    public ResponseEntity<Map<String, String>> habilitarTexto(
            @PathVariable("codt") Integer codt) {

        textoService.habilitarTexto(codt);

        return ResponseEntity.ok(
                Map.of(
                    "mensaje",
                    "Texto habilitado correctamente."
                )
        );
    }

    // ==========================================
    // MANEJO DE ERRORES DE VALIDACIÓN
    // ==========================================
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>>
            manejarArchivoGrande(
                MaxUploadSizeExceededException error) {

        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(
                    Map.of(
                        "mensaje",
                        "El documento no debe superar los 50 MB."
                    )
                );
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> manejarError(
            RuntimeException error) {

        return ResponseEntity
                .badRequest()
                .body(
                    Map.of("mensaje", error.getMessage())
                );
    }
}