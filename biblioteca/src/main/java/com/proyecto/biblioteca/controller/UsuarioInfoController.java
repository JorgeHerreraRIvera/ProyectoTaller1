package com.proyecto.biblioteca.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.Dto.response.UsuarioInfoResponseDTO;
import com.proyecto.biblioteca.model.DatoE;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.service.IUsuarioInfoService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioInfoController {

    @Autowired
    private IUsuarioInfoService usuarioInfoService;

    @GetMapping("/info")
    public UsuarioInfoResponseDTO obtenerInformacion(
            Authentication authentication) {

        String login = authentication.getName();

        System.out.println("=================================");
        System.out.println("CONSULTANDO INFORMACIÓN DEL USUARIO");
        System.out.println("Login autenticado: " + login);
        System.out.println("=================================");

        PersonaE persona =
                usuarioInfoService.obtenerPersonaPorLogin(login);

        DatoE dato =
                usuarioInfoService.obtenerDatoPorLogin(login);

        String nombreCompleto =
                persona.getNombre()
                + " "
                + (persona.getAp() != null ? persona.getAp() : "")
                + " "
                + (persona.getAm() != null ? persona.getAm() : "");

        nombreCompleto = nombreCompleto.trim()
                .replaceAll("\\s+", " ");

        return UsuarioInfoResponseDTO.builder()
                .fecha(null)
                .cedula(dato.getCi())
                .user(nombreCompleto)
                .username(login)
                .foto(persona.getFoto())
                .build();
    }
}