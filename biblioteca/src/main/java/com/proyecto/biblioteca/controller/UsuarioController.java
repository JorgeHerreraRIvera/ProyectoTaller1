package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.request.AsignarAccesoDTO;
import com.proyecto.biblioteca.dto.request.ModificarPasswordDTO;
import com.proyecto.biblioteca.repository.UsuarioRepo;
import com.proyecto.biblioteca.service.IUsuarioService;

@RestController
public class UsuarioController {

    private final IUsuarioService usuarioService;
    private final UsuarioRepo usuarioRepo;

    public UsuarioController(
            IUsuarioService usuarioService,
            UsuarioRepo usuarioRepo) {

        this.usuarioService = usuarioService;
        this.usuarioRepo = usuarioRepo;
    }

    // Comprobar autenticación
    @GetMapping("/usuarios/prueba")
    public String prueba(Authentication authentication) {

        System.out.println("=================================");
        System.out.println("ENDPOINT PROTEGIDO");
        System.out.println("Usuario autenticado: "
                + authentication.getName());
        System.out.println("=================================");

        return "Acceso autorizado. Usuario autenticado: "
                + authentication.getName();
    }

    // B-4.5 Asignar datos de acceso
    @PostMapping("/usuarios/asignar-acceso")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> asignarDatosAcceso(
            @RequestBody AsignarAccesoDTO dto) {

        if (dto == null || dto.codper() == null) {
            throw new IllegalArgumentException(
                "Debe seleccionar una persona."
            );
        }

        if (dto.login() == null ||
                dto.login().isBlank()) {

            throw new IllegalArgumentException(
                "Debe ingresar un nombre de usuario."
            );
        }

        if (dto.password() == null ||
                dto.password().isBlank()) {

            throw new IllegalArgumentException(
                "Debe ingresar una contraseña."
            );
        }

        if (dto.repetirPassword() == null ||
                dto.repetirPassword().isBlank()) {

            throw new IllegalArgumentException(
                "Debe repetir la contraseña."
            );
        }

        if (!dto.password().equals(dto.repetirPassword())) {
            throw new IllegalArgumentException(
                "Las contraseñas no coinciden."
            );
        }

        usuarioService.asignarDatosAcceso(
            dto.codper(),
            dto.login(),
            dto.password()
        );

        return Map.of(
            "mensaje",
            "Los datos de acceso fueron asignados correctamente. (mensajeDelBACK)"
        );
    }

    // Consultar personas con datos de acceso
    @GetMapping("/usuarios/personas-con-acceso")
    public List<Integer> personasConAcceso() {

        return usuarioRepo.obtenerCodigosPersonasConAcceso();
    }

    // B-4.6 Consultar nombre de usuario
    @GetMapping("/usuarios/persona/{codper}")
    public ResponseEntity<Map<String, String>> obtenerUsuarioPersona(
            @PathVariable Integer codper) {

        return usuarioRepo.findByCodper(codper)
            .map(usuario -> ResponseEntity.ok(
                Map.of("login", usuario.getUsername())
            ))
            .orElseGet(() ->
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "mensaje",
                        "La persona no tiene datos de acceso."
                    ))
            );
    }

    // B-4.6 Modificar contraseña
    @PutMapping("/usuarios/modificar-password")
    public ResponseEntity<Map<String, String>> modificarPassword(
            @RequestBody ModificarPasswordDTO dto) {

        if (dto == null || dto.codper() == null) {
            throw new IllegalArgumentException(
                "Debe seleccionar una persona."
            );
        }

        if (dto.password() == null ||
                dto.password().isBlank()) {

            throw new IllegalArgumentException(
                "Debe ingresar la nueva contraseña."
            );
        }

        if (dto.repetirPassword() == null ||
                dto.repetirPassword().isBlank()) {

            throw new IllegalArgumentException(
                "Debe repetir la nueva contraseña."
            );
        }

        if (!dto.password().equals(dto.repetirPassword())) {
            throw new IllegalArgumentException(
                "Las contraseñas no coinciden."
            );
        }

        usuarioService.modificarPassword(
            dto.codper(),
            dto.password()
        );

        return ResponseEntity.ok(
            Map.of(
                "mensaje",
                "La contraseña fue modificada correctamente. (mensajeDelBACK)"
            )
        );
    }
}