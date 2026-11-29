package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.model.ProcesoE;
import com.proyecto.biblioteca.service.IProcesoService;

@RestController
@RequestMapping("/menus")
public class ProcesoController {

    @Autowired
    private IProcesoService procesoService;

    @GetMapping("/{codm}/procesos")
    public List<ProcesoE> obtenerProcesos(
            @PathVariable Integer codm) {

        System.out.println("=================================");
        System.out.println("CONSULTANDO PROCESOS DEL MENÚ");
        System.out.println("Código del menú: " + codm);
        System.out.println("=================================");

        return procesoService.obtenerProcesosPorMenu(codm);
    }
}