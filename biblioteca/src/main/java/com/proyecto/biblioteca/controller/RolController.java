package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.RolE;
import com.proyecto.biblioteca.service.IRolService;

@RestController
@RequestMapping("/usuarios")
public class RolController {

    private final IRolService rolService;

    public RolController(IRolService rolService) {
        this.rolService = rolService;
    }

    @GetMapping("/{login}/roles")
    public List<RolE> obtenerRoles(@PathVariable String login) {

        System.out.println("=================================");
        System.out.println("CONSULTANDO ROLES DEL USUARIO");
        System.out.println("Login: " + login);
        System.out.println("=================================");

        return rolService.obtenerRolesPorLogin(login);
    }
}