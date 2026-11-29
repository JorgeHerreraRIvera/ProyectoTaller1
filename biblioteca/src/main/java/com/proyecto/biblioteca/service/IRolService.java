package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.RolE;

public interface IRolService {

    List<RolE> obtenerRolesPorLogin(String login);
}