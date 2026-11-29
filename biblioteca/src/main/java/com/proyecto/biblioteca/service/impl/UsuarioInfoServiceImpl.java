package com.proyecto.biblioteca.service.impl;

import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.model.DatoE;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.UsuarioE;
import com.proyecto.biblioteca.repository.DatoRepo;
import com.proyecto.biblioteca.repository.PersonaRepo;
import com.proyecto.biblioteca.repository.UsuarioRepo;
import com.proyecto.biblioteca.service.IUsuarioInfoService;


@Service
public class UsuarioInfoServiceImpl
        implements IUsuarioInfoService {

    private final UsuarioRepo usuarioRepo;
    private final PersonaRepo personaRepo;
    private final DatoRepo datoRepo;
    
    public UsuarioInfoServiceImpl(
            UsuarioRepo usuarioRepo,
            PersonaRepo personaRepo,
            DatoRepo datoRepo) {

        this.usuarioRepo = usuarioRepo;
        this.personaRepo = personaRepo;
        this.datoRepo = datoRepo;
    }

    @Override
    public PersonaE obtenerPersonaPorLogin(String login) {

        UsuarioE usuario = usuarioRepo.findByLogin(login)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado: " + login));

        return personaRepo.findByCodper(usuario.getCodper())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Persona no encontrada para el usuario: "
                                + login));
    }


	@Override
	public DatoE obtenerDatoPorLogin(String login) {
	
	    // Buscar usuario existente
	    UsuarioE usuario = usuarioRepo.findByLogin(login)
	            .orElseThrow(() ->
	                    new RuntimeException(
	                            "Usuario no encontrado: " + login));
	
	    // La CI es opcional: devolver null si no existe
	    return datoRepo.findByCodper(usuario.getCodper())
	            .orElse(null);
	}

}