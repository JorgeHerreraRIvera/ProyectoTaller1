
package com.proyecto.biblioteca.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.MenuE;
import com.proyecto.biblioteca.model.Dto.request.MenuRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.MenuPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.ProcesoPaginaDTO;
import com.proyecto.biblioteca.service.IMenuService;

@RestController
@RequestMapping("/api/menus")
public class GestionMenuController {

    private final IMenuService menuService;

    public GestionMenuController(
            IMenuService menuService) {

        this.menuService = menuService;
    }

    // B-16: LISTAR

    @GetMapping
    public MenuPaginaDTO listarMenus(

            @RequestParam(defaultValue = "")
            String filtro,

            @RequestParam(required = false)
            Integer estado,

            @RequestParam(defaultValue = "0")
            Integer pagina) {

        return menuService.listarMenus(
                filtro,
                estado,
                pagina);
    }

    // B-16.1: ADICIONAR

    @PostMapping
    public ResponseEntity<Map<String, Object>> adicionarMenu(
            @RequestBody MenuRequestDTO datos) {

        MenuE menu = menuService.adicionarMenu(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "codm", menu.getCodm(),
                        "nombre", menu.getNombre(),
                        "estado", menu.getEstado(),
                        "mensaje",
                        "Menú adicionado correctamente. (mensajeDelBACK)"
                ));
    }

    // B-16.2: MODIFICAR

    @PutMapping("/{codm}")
    public Map<String, Object> modificarMenu(
            @PathVariable Integer codm,
            @RequestBody MenuRequestDTO datos) {

        MenuE menu = menuService.modificarMenu(codm, datos);

        return Map.of(
                "codm", menu.getCodm(),
                "nombre", menu.getNombre(),
                "estado", menu.getEstado(),
                "mensaje",
                "Menú modificado correctamente. (mensajeDelBACK)"
        );
    }

    // B-16.3: ELIMINAR

    @DeleteMapping("/{codm}")
    public Map<String, String> eliminarMenu(
            @PathVariable Integer codm) {

        menuService.eliminarMenu(codm);

        return Map.of(
                "mensaje",
                "Menú dado de baja correctamente. (mensajeDelBACK)"
        );
    }

    // B-16.4: HABILITAR

    @PutMapping("/{codm}/habilitar")
    public Map<String, String> habilitarMenu(
            @PathVariable Integer codm) {

        menuService.habilitarMenu(codm);

        return Map.of(
                "mensaje",
                "Menú habilitado correctamente. (mensajeDelBACK)"
        );
    }

    // B-17: LISTAR PROCESOS

    @GetMapping("/{codm}/procesos")
    public ProcesoPaginaDTO listarProcesos(

            @PathVariable Integer codm,

            @RequestParam(defaultValue = "")
            String filtro,

            @RequestParam(defaultValue = "2")
            Integer tipo,

            @RequestParam(defaultValue = "0")
            Integer pagina) {

        return menuService.listarProcesos(
                codm,
                filtro,
                tipo,
                pagina);
    }

    // B-17: ASIGNAR

    @PutMapping("/{codm}/procesos/{codp}")
    public Map<String, String> asignarProceso(
            @PathVariable Integer codm,
            @PathVariable Integer codp) {

        menuService.asignarProceso(codm, codp);

        return Map.of(
                "mensaje",
                "Proceso asignado correctamente. (mensajeDelBACK)");
    }
    
    // B-17: QUITAR ASIGNACION

    @DeleteMapping("/{codm}/procesos/{codp}")
    public Map<String, String> quitarProceso(
            @PathVariable Integer codm,
            @PathVariable Integer codp) {

        menuService.quitarProceso(codm, codp);

        return Map.of(
                "mensaje",
                "Asignación eliminada correctamente. (mensajeDelBACK)");
    }

    // MANEJO DE ERRORES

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
                        error.getMessage()));
    }
}