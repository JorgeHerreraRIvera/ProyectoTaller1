package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.MenuE;
import com.proyecto.biblioteca.service.IMenuService;

@RestController
@RequestMapping("/roles")
public class MenuController {

    @Autowired
    private IMenuService menuService;

    @GetMapping("/{codr}/menus")
    public List<MenuE> obtenerMenus(
            @PathVariable Integer codr) {

        System.out.println("=================================");
        System.out.println("CONSULTANDO MENÚS DEL ROL");
        System.out.println("Código del rol: " + codr);
        System.out.println("=================================");

        return menuService.obtenerMenusPorRol(codr);
    }
}