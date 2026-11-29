package com.proyecto.biblioteca.security.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.exception.ResourceNotFoundException;
import com.proyecto.biblioteca.repository.UsuarioRepo;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UsuarioRepo usuarioRepo;

    @Override
    public UserDetails loadUserByUsername(String login) {

        System.out.println("Buscando usuario en la BBDD: " + login);

        return usuarioRepo.findByLogin(login)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con el login: " + login));
    }
}