package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.MenuE;

public interface IMenuService {

    List<MenuE> obtenerMenusPorRol(Integer codr);
}