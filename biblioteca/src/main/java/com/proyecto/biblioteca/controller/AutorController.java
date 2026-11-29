
package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.AutorE;
import com.proyecto.biblioteca.service.IAutorService;

@RestController
@RequestMapping("/autores")
public class AutorController {

    private final IAutorService autorService;

    public AutorController(IAutorService autorService) {
        this.autorService = autorService;
    }

    // B-9: Listar
    @GetMapping
    public List<AutorE> listarAutores() {
        return autorService.listarAutores();
    }

    // Buscar por código
    @GetMapping("/{coda}")
    public AutorE buscarAutor(@PathVariable Integer coda) {
        return autorService.buscarPorCodigo(coda);
    }

    // B-9.1: Adicionar
    @PostMapping
    public ResponseEntity<AutorE> adicionarAutor(
        @RequestBody AutorRequest datos
    ) {

        AutorE nuevo = autorService.adicionarAutor(
            datos.nombre(),
            datos.ap(),
            datos.am(),
            datos.genero()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(nuevo);
    }

    // B-9.2: Modificar
    @PutMapping("/{coda}")
    public AutorE modificarAutor(
        @PathVariable Integer coda,
        @RequestBody AutorRequest datos
    ) {

        return autorService.modificarAutor(
            coda,
            datos.nombre(),
            datos.ap(),
            datos.am(),
            datos.genero()
        );
    }

    // B-9.3: Dar de baja
    @PutMapping("/{coda}/eliminar")
    public AutorE eliminarAutor(@PathVariable Integer coda) {
        return autorService.eliminarAutor(coda);
    }

    // B-9.4: Habilitar
    @PutMapping("/{coda}/habilitar")
    public AutorE habilitarAutor(@PathVariable Integer coda) {
        return autorService.habilitarAutor(coda);
    }

    // Validaciones
    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> manejarError(
        RuntimeException error
    ) {

        return ResponseEntity
            .badRequest()
            .body(Map.of("mensaje", error.getMessage()));
    }

    public record AutorRequest(
        String nombre,
        String ap,
        String am,
        String genero
    ) {
    }
}
