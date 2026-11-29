package com.proyecto.biblioteca.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.Dto.request.LoginRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.AuthResponseDTO;
import com.proyecto.biblioteca.model.DatoE;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.security.jwt.JwtUtils;
import com.proyecto.biblioteca.service.IUsuarioInfoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private IUsuarioInfoService usuarioInfoService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO loginDTO) {
        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    loginDTO.getLogin(),
                                    loginDTO.getPassword()
                            )
                    );

            String login = authentication.getName();

            String token =
                    jwtUtils.generateToken(login);

            PersonaE persona =
                    usuarioInfoService.obtenerPersonaPorLogin(login);

            DatoE dato =
                    usuarioInfoService.obtenerDatoPorLogin(login);

            String nombreCompleto =
                    persona.getNombre()
                    + " "
                    + (persona.getAp() != null
                            ? persona.getAp()
                            : "")
                    + " "
                    + (persona.getAm() != null
                            ? persona.getAm()
                            : "");

            nombreCompleto = nombreCompleto
                    .trim()
                    .replaceAll("\\s+", " ");

            String fecha =
                    LocalDate.now().toString();

            AuthResponseDTO response =
                    AuthResponseDTO.builder()
                            .login(login)
                            .message("Inicio de sesión exitoso.")
                            .jwt(token)
                            .status(true)
							.fecha(fecha)
							.cedula(dato != null ? dato.getCi() : null)
							.user(nombreCompleto)
                            .username(login)
                            .foto(persona.getFoto())
                            .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {

            AuthResponseDTO response =
                    AuthResponseDTO.builder()
                            .login(null)
                            .message(
                                "Usuario o contraseña incorrectos.")
                            .jwt(null)
                            .status(false)
                            .fecha(null)
                            .cedula(null)
                            .user(null)
                            .username(null)
                            .foto(null)
                            .build();

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }
    }
}