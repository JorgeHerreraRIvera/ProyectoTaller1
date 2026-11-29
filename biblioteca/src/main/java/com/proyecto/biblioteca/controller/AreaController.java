
package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.AreaE;
import com.proyecto.biblioteca.service.IAreaService;

@RestController
@RequestMapping("/areas")
public class AreaController {

    private final IAreaService areaService;

    public AreaController(IAreaService areaService) {
        this.areaService = areaService;
    }

    // LISTAR TODAS LAS AREAS
    @GetMapping
    public List<AreaE> listarAreas() {
        return areaService.listarAreas();
    }

    // BUSCAR AREA POR CODIGO
    @GetMapping("/{coda}")
    public AreaE buscarPorCodigo(
            @PathVariable Integer coda) {

        return areaService.buscarPorCodigo(coda);
    }

    // ADICIONAR NUEVA AREA
    @PostMapping
    public ResponseEntity<AreaE> adicionarArea(
            @RequestBody Map<String, String> datos) {

        AreaE area = areaService.adicionarArea(
            datos.get("nombre")
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(area);
    }

    // MODIFICAR AREA
    @PutMapping("/{coda}")
    public AreaE modificarArea(
            @PathVariable Integer coda,
            @RequestBody Map<String, String> datos) {

        return areaService.modificarArea(
            coda,
            datos.get("nombre")
        );
    }

    // ELIMINAR LOGICAMENTE AREA
    @PutMapping("/{coda}/eliminar")
    public AreaE eliminarArea(
            @PathVariable Integer coda) {

        return areaService.eliminarArea(coda);
    }

    // HABILITAR AREA
    @PutMapping("/{coda}/habilitar")
    public AreaE habilitarArea(
            @PathVariable Integer coda) {

        return areaService.habilitarArea(coda);
    }

    // MANEJAR ERRORES DE VALIDACION
    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> manejarError(
            RuntimeException ex) {

        return ResponseEntity
            .badRequest()
            .body(Map.of("mensaje", ex.getMessage()));
    }
}
