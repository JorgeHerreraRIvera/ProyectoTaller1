
package com.proyecto.biblioteca.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.request.AsignarAccesoDTO;
import com.proyecto.biblioteca.service.IUsuarioService;

import java.util.List;
import com.proyecto.biblioteca.repository.UsuarioRepo;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import com.proyecto.biblioteca.dto.request.ModificarPasswordDTO;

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

    // Endpoint existente: prueba de autenticación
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
    public void asignarDatosAcceso(
            @RequestBody AsignarAccesoDTO dto) {

        // Validar que se haya seleccionado una persona
        if (dto.codper() == null) {
            throw new IllegalArgumentException(
                "Debe seleccionar una persona."
            );
        }

        // Validar que las contraseñas coincidan
        if (dto.password() == null ||
                !dto.password().equals(dto.repetirPassword())) {

            throw new IllegalArgumentException(
                "Las contraseñas no coinciden."
            );
        }

        // Registrar credenciales mediante el servicio
        usuarioService.asignarDatosAcceso(
                dto.codper(),
                dto.login(),
                dto.password()
        );
    }

    // B-4.5 Personas que tienen datos de acceso
    @GetMapping("/usuarios/personas-con-acceso")
    public List<Integer> personasConAcceso() {

        return usuarioRepo.obtenerCodigosPersonasConAcceso();
    }

    // B-4.6 Consultar nombre de usuario por persona
    @GetMapping("/usuarios/persona/{codper}")
    public ResponseEntity<Map<String, String>> obtenerUsuarioPersona(
            @PathVariable Integer codper) {

        return usuarioRepo.findByCodper(codper)
                .map(usuario -> ResponseEntity.ok(
                        Map.of("login", usuario.getUsername())
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // B-4.6 Modificar datos de acceso
    @PutMapping("/usuarios/modificar-password")
    public ResponseEntity<Void> modificarPassword(
            @RequestBody ModificarPasswordDTO dto) {

        if (dto.password() == null ||
            !dto.password().equals(dto.repetirPassword())) {

            throw new IllegalArgumentException(
                "Las contraseñas no coinciden."
            );
        }

        usuarioService.modificarPassword(
            dto.codper(),
            dto.password()
        );

        return ResponseEntity.noContent().build();
    }

}
