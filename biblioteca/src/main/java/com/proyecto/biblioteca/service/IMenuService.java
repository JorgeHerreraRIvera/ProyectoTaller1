
package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.MenuE;
import com.proyecto.biblioteca.model.Dto.request.MenuRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.MenuPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.ProcesoPaginaDTO;

public interface IMenuService {

    // METODO EXISTENTE

    List<MenuE> obtenerMenusPorRol(Integer codr);

    // B-16

    MenuPaginaDTO listarMenus(
            String filtro,
            Integer estado,
            Integer pagina);

    // B-16.1

    MenuE adicionarMenu(MenuRequestDTO datos);

    // B-16.2

    MenuE modificarMenu(
            Integer codm,
            MenuRequestDTO datos);

    // B-16.3

    void eliminarMenu(Integer codm);

    // B-16.4

    void habilitarMenu(Integer codm);

    // B-17

    ProcesoPaginaDTO listarProcesos(
            Integer codm,
            String filtro,
            Integer tipo,
            Integer pagina);

    void asignarProceso(
            Integer codm,
            Integer codp);

    void quitarProceso(
            Integer codm,
            Integer codp);
}