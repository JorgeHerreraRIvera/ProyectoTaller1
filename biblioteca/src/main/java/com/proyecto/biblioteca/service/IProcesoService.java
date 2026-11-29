package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.ProcesoE;

public interface IProcesoService {

    List<ProcesoE> obtenerProcesosPorMenu(Integer codm);
}