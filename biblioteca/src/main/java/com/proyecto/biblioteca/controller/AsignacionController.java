package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.model.Dto.response.AsignacionItemDTO;
import com.proyecto.biblioteca.service.IAsignacionService;

@RestController
@RequestMapping("/api/asignaciones")
public class AsignacionController {

    private final IAsignacionService asignacionService;

    public AsignacionController(
            IAsignacionService asignacionService) {

        this.asignacionService = asignacionService;
    }

    // ==========================================
    // B-18: ASIGNAR MENUS A ROL
    // ==========================================

    @GetMapping("/roles")
    public List<AsignacionItemDTO> listarRoles() {

        return asignacionService.listarRoles();
    }

    @GetMapping("/roles/{codr}/menus")
    public List<AsignacionItemDTO> listarMenus(
            @PathVariable Integer codr) {

        return asignacionService.listarMenus(codr);
    }

    @PutMapping("/roles/{codr}/menus/{codm}")
    public Map<String, String> asignarMenu(
            @PathVariable Integer codr,
            @PathVariable Integer codm) {

        asignacionService.cambiarMenu(
                codr, codm, true);

        return Map.of(
                "mensaje",
                "Menú asignado correctamente. (mensajeDelBACK)");
    }

    @DeleteMapping("/roles/{codr}/menus/{codm}")
    public Map<String, String> quitarMenu(
            @PathVariable Integer codr,
            @PathVariable Integer codm) {

        asignacionService.cambiarMenu(
                codr, codm, false);

        return Map.of(
                "mensaje",
                "Asignación de menú eliminada. (mensajeDelBACK)");
    }

    // ==========================================
    // B-19: ASIGNAR ROLES A USUARIO
    // ==========================================

    @GetMapping("/usuarios")
    public List<AsignacionItemDTO> listarUsuarios() {

        return asignacionService.listarUsuarios();
    }

    @GetMapping("/usuarios/{login}/roles")
    public List<AsignacionItemDTO> listarRolesUsuario(
            @PathVariable String login) {

        return asignacionService.listarRolesUsuario(login);
    }

    @PutMapping("/usuarios/{login}/roles/{codr}")
    public Map<String, String> asignarRol(
            @PathVariable String login,
            @PathVariable Integer codr,
            Authentication authentication) {

        asignacionService.cambiarRol(
                login,
                codr,
                true,
                authentication.getName());

        return Map.of(
                "mensaje",
                "Rol asignado correctamente. (mensajeDelBACK)");
    }

    @DeleteMapping("/usuarios/{login}/roles/{codr}")
    public Map<String, String> quitarRol(
            @PathVariable String login,
            @PathVariable Integer codr,
            Authentication authentication) {

        asignacionService.cambiarRol(
                login,
                codr,
                false,
                authentication.getName());

        return Map.of(
                "mensaje",
                "Asignación de rol eliminada. (mensajeDelBACK)");
    }

    // ==========================================
    // CONTROL DE ERRORES
    // ==========================================

    @ExceptionHandler({
        IllegalArgumentException.class,
        IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> manejarError(
            RuntimeException error) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "mensaje",
                        error.getMessage()));
    }
}