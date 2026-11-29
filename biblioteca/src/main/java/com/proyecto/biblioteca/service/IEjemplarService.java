package com.proyecto.biblioteca.service;

import com.proyecto.biblioteca.model.Dto.request.EjemplarRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarResponseDTO;

public interface IEjemplarService {

    EjemplarPaginaDTO listarEjemplares(
            Integer codt,
            Integer estado,
            Integer pagina
    );

    EjemplarResponseDTO obtenerEjemplar(
            Integer codinv
    );

    EjemplarResponseDTO adicionarEjemplar(
            EjemplarRequestDTO datos,
            String login
    );

    EjemplarResponseDTO modificarEjemplar(
            Integer codinv,
            EjemplarRequestDTO datos
    );

    void eliminarEjemplar(
            Integer codinv,
            String login
    );

    void habilitarEjemplar(
            Integer codinv
    );
}