package com.proyecto.biblioteca.controller;

import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import org.springframework.core.io.Resource;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.CacheControl;

import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.Dto.response.DigitalPaginaDTO;
import com.proyecto.biblioteca.service.IDigitalService;

@RestController
@RequestMapping("/api/digital")
public class DigitalController {

    private final IDigitalService digitalService;

    public DigitalController(
            IDigitalService digitalService) {

        this.digitalService = digitalService;
    }

    // ==========================================
    // B-20: BUSCAR EJEMPLARES DIGITALES
    // ==========================================

    @GetMapping("/buscar")
    public DigitalPaginaDTO buscarDigitales(

            @RequestParam(defaultValue = "")
            String titulo,

            @RequestParam(defaultValue = "")
            String autor,

            @RequestParam(required = false)
            Integer coda,

            @RequestParam(required = false)
            Integer code,

            @RequestParam(required = false)
            Integer codtipo,

            @RequestParam(defaultValue = "0")
            Integer pagina) {

        return digitalService.buscarDigitales(
                titulo,
                autor,
                coda,
                code,
                codtipo,
                pagina
        );
    }

    // ==========================================
    // B-20: CATALOGOS DE BUSQUEDA
    // ==========================================

    @GetMapping("/catalogos")
    public Map<String, List<Map<String, Object>>>
            obtenerCatalogos() {

        return digitalService.obtenerCatalogos();
    }

    // ==========================================
    // B-20.1: VISUALIZAR DOCUMENTO
    // ==========================================

    @GetMapping("/documento/{codt}/{codtipo}")
    public ResponseEntity<Resource> visualizarDocumento(

            @PathVariable Integer codt,

            @PathVariable Integer codtipo

    ) throws IOException {

        Resource documento =
                digitalService.obtenerDocumento(
                    codt,
                    codtipo
                );

        String nombre =
                documento.getFilename();

        if (nombre == null) {

            throw new FileNotFoundException(
                "Documento no disponible."
            );
        }

        String nombreMinuscula =
                nombre.toLowerCase(Locale.ROOT);

        MediaType tipoContenido;

        String extension;

        if (nombreMinuscula.endsWith(".pdf")) {

            tipoContenido =
                    MediaType.APPLICATION_PDF;

            extension = ".pdf";

        } else if (
                nombreMinuscula.endsWith(".docx")) {

            tipoContenido = MediaType.parseMediaType(
                "application/vnd.openxmlformats-"
                + "officedocument.wordprocessingml.document"
            );

            extension = ".docx";

        } else if (
                nombreMinuscula.endsWith(".txt")) {

            tipoContenido = MediaType.parseMediaType(
                "text/plain;charset=UTF-8"
            );

            extension = ".txt";

        } else {

            throw new IllegalArgumentException(
                "Formato de documento no permitido."
            );
        }

        String nombrePublico =
                "documento-" + codt
                + "-" + codtipo
                + extension;

        return ResponseEntity.ok()

                .contentType(tipoContenido)

                .contentLength(
                    documento.contentLength()
                )

                .cacheControl(
                    CacheControl.noStore()
                )

                .header(
                    "X-Content-Type-Options",
                    "nosniff"
                )

                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\""
                    + nombrePublico
                    + "\""
                )

                .body(documento);
    }

	 // ==========================================
	 // CONTROL DE ERRORES
	 // ==========================================
	
	 @ExceptionHandler(IllegalArgumentException.class)
	 public ResponseEntity<Map<String, String>>
	         manejarErrorValidacion(
	                 IllegalArgumentException error) {
	
	     return ResponseEntity.badRequest()
	             .body(Map.of(
	                 "mensaje",
	                 error.getMessage() + " (mensajeDelBACK)"
	             ));
	 }
	
	 @ExceptionHandler(FileNotFoundException.class)
	 public ResponseEntity<Map<String, String>>
	         manejarDocumentoNoEncontrado(
	                 FileNotFoundException error) {
	
	     return ResponseEntity.status(404)
	             .body(Map.of(
	                 "mensaje",
	                 "Documento digital no disponible. (mensajeDelBACK)"
	             ));
	 }
	
	 @ExceptionHandler(IOException.class)
	 public ResponseEntity<Map<String, String>>
	         manejarErrorArchivo(
	                 IOException error) {
	
	     return ResponseEntity.status(500)
	             .body(Map.of(
	                 "mensaje",
	                 "No se pudo recuperar el documento. (mensajeDelBACK)"
	             ));
	 }
}