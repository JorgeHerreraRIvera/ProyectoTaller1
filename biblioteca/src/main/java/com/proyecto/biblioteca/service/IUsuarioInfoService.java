package com.proyecto.biblioteca.service;

import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.DatoE;

public interface IUsuarioInfoService {

    PersonaE obtenerPersonaPorLogin(String login);

    DatoE obtenerDatoPorLogin(String login);
}