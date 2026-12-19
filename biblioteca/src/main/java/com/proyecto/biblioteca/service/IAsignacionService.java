package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.Dto.response.AsignacionItemDTO;

public interface IAsignacionService {

    // B-18

    List<AsignacionItemDTO> listarRoles();

    List<AsignacionItemDTO> listarMenus(Integer codr);

    void cambiarMenu(
            Integer codr,
            Integer codm,
            boolean asignado);

    // B-19

    List<AsignacionItemDTO> listarUsuarios();

    List<AsignacionItemDTO> listarRolesUsuario(
            String login);

    void cambiarRol(
            String login,
            Integer codr,
            boolean asignado,
            String usuarioActual);
}