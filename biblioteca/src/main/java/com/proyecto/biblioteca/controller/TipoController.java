
package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.TipoE;
import com.proyecto.biblioteca.service.ITipoService;

@RestController
@RequestMapping("/tipos")
public class TipoController {

    private final ITipoService tipoService;

    public TipoController(ITipoService tipoService) {
        this.tipoService = tipoService;
    }

    // =====================================
    // B-8: LISTAR TIPOS
    // GET /tipos
    // =====================================

    @GetMapping
    public List<TipoE> listarTipos() {
        return tipoService.listarTipos();
    }

    // =====================================
    // BUSCAR TIPO POR CÓDIGO
    // GET /tipos/{codtipo}
    // =====================================

    @GetMapping("/{codtipo}")
    public TipoE buscarTipo(
            @PathVariable Integer codtipo) {

        return tipoService.buscarPorCodigo(codtipo);
    }

    // =====================================
    // B-8.1: ADICIONAR TIPO
    // POST /tipos
    // =====================================

    @PostMapping
    public ResponseEntity<TipoE> adicionarTipo(
            @RequestBody TipoRequest datos) {

        TipoE nuevo = tipoService.adicionarTipo(
            datos.nombre(),
            datos.sw()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(nuevo);
    }

    // =====================================
    // B-8.2: MODIFICAR TIPO
    // PUT /tipos/{codtipo}
    // =====================================

    @PutMapping("/{codtipo}")
    public TipoE modificarTipo(
            @PathVariable Integer codtipo,
            @RequestBody TipoRequest datos) {

        return tipoService.modificarTipo(
            codtipo,
            datos.nombre(),
            datos.sw()
        );
    }

    // =====================================
    // DAR DE BAJA
    // PUT /tipos/{codtipo}/eliminar
    // =====================================

    @PutMapping("/{codtipo}/eliminar")
    public TipoE eliminarTipo(
            @PathVariable Integer codtipo) {

        return tipoService.eliminarTipo(codtipo);
    }

    // =====================================
    // HABILITAR
    // PUT /tipos/{codtipo}/habilitar
    // =====================================

    @PutMapping("/{codtipo}/habilitar")
    public TipoE habilitarTipo(
            @PathVariable Integer codtipo) {

        return tipoService.habilitarTipo(codtipo);
    }

    // =====================================
    // MANEJO DE ERRORES
    // =====================================

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>>
            manejarError(RuntimeException error) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "mensaje",
                error.getMessage()
            ));
    }

    // =====================================
    // DATOS RECIBIDOS DESDE ANGULAR
    // =====================================

    public record TipoRequest(
        String nombre,
        Integer sw
    ) {
    }

}
