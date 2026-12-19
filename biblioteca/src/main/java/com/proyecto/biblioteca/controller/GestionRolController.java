
package com.proyecto.biblioteca.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.RolE;
import com.proyecto.biblioteca.model.Dto.request.RolRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.RolPaginaDTO;
import com.proyecto.biblioteca.service.IRolService;

@RestController
@RequestMapping("/api/roles")
public class GestionRolController {

    private final IRolService rolService;

    public GestionRolController(
            IRolService rolService) {

        this.rolService = rolService;
    }

    // B-15: LISTAR

    @GetMapping
    public RolPaginaDTO listarRoles(

            @RequestParam(defaultValue = "")
            String filtro,

            @RequestParam(required = false)
            Integer estado,

            @RequestParam(defaultValue = "0")
            Integer pagina) {

        return rolService.listarRoles(
                filtro,
                estado,
                pagina);
    }

 // B-15.1: ADICIONAR

    @PostMapping
    public ResponseEntity<Map<String, Object>> adicionarRol(
            @RequestBody RolRequestDTO datos) {

        RolE rol = rolService.adicionarRol(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "codr", rol.getCodr(),
                        "nombre", rol.getNombre(),
                        "estado", rol.getEstado(),
                        "mensaje",
                        "Rol adicionado correctamente. (mensajeDelBACK)"
                ));
    }

    // B-15.2: MODIFICAR

    @PutMapping("/{codr}")
    public Map<String, Object> modificarRol(
            @PathVariable Integer codr,
            @RequestBody RolRequestDTO datos) {

        RolE rol = rolService.modificarRol(codr, datos);

        return Map.of(
                "codr", rol.getCodr(),
                "nombre", rol.getNombre(),
                "estado", rol.getEstado(),
                "mensaje",
                "Rol modificado correctamente. (mensajeDelBACK)"
        );
    }

    // B-15.3: ELIMINAR

    @DeleteMapping("/{codr}")
    public Map<String, String> eliminarRol(
            @PathVariable Integer codr) {

        rolService.eliminarRol(codr);

        return Map.of(
                "mensaje",
                "Rol dado de baja correctamente. (mensajeDelBACK)"
        );
    }

    // B-15.4: HABILITAR

    @PutMapping("/{codr}/habilitar")
    public Map<String, String> habilitarRol(
            @PathVariable Integer codr) {

        rolService.habilitarRol(codr);

        return Map.of(
                "mensaje",
                "Rol habilitado correctamente. (mensajeDelBACK)"
        );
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
