
package com.proyecto.biblioteca.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.UsuarioE;
import com.proyecto.biblioteca.repository.PersonaRepo;
import com.proyecto.biblioteca.repository.UsuarioRepo;
import com.proyecto.biblioteca.service.IUsuarioService;
import com.proyecto.biblioteca.util.Constantes;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    private final UsuarioRepo usuarioRepo;
    private final PersonaRepo personaRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(
            UsuarioRepo usuarioRepo,
            PersonaRepo personaRepo,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepo = usuarioRepo;
        this.personaRepo = personaRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // B-4.5 Asignar nombre de usuario y contraseña
    @Override
    @Transactional
    public UsuarioE asignarDatosAcceso(
            Integer codper,
            String login,
            String password) {

        // Validar nombre de usuario
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Debe ingresar un nombre de usuario."
            );
        }

        login = login.trim();

        // Validar contraseña
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                "Debe ingresar una contraseña."
            );
        }

        // Buscar persona
        PersonaE persona = personaRepo.findById(codper)
            .orElseThrow(() -> new IllegalArgumentException(
                "La persona no existe."
            ));

        // Comprobar que esté activa
        if (!Constantes.ESTADO_ACTIVO.equals(persona.getEstado())) {
            throw new IllegalArgumentException(
                "No se pueden asignar datos de acceso a una persona dada de baja."
            );
        }

        // Evitar nombres de usuario duplicados
        if (usuarioRepo.existsByLogin(login)) {
            throw new IllegalArgumentException(
                "El nombre de usuario ya existe."
            );
        }

        // Respetar la restricción UNIQUE de codper
        if (usuarioRepo.existsByCodper(codper)) {
            throw new IllegalArgumentException(
                "La persona ya tiene una cuenta de acceso."
            );
        }

        // Crear cuenta
        UsuarioE usuario = new UsuarioE();

        usuario.setLogin(login);
        usuario.setPasswd(passwordEncoder.encode(password));
        usuario.setEstado(Constantes.ESTADO_ACTIVO);
        usuario.setCodper(codper);

        return usuarioRepo.save(usuario);
    }

    // B-4.6 Modificar contraseña de una cuenta existente
    @Override
    @Transactional
    public void modificarPassword(
            Integer codper,
            String nuevaPassword) {

        if (codper == null) {
            throw new IllegalArgumentException(
                "Debe seleccionar una persona."
            );
        }

        if (nuevaPassword == null ||
                nuevaPassword.isBlank()) {
            throw new IllegalArgumentException(
                "Debe ingresar la nueva contraseña."
            );
        }

        UsuarioE usuario = usuarioRepo.findByCodper(codper)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "La persona no tiene datos de acceso."
                )
            );

        usuario.setPasswd(
            passwordEncoder.encode(nuevaPassword)
        );

        usuarioRepo.save(usuario);
    }

}
