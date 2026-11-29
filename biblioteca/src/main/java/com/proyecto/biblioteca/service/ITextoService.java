package com.proyecto.biblioteca.service;

import com.proyecto.biblioteca.model.Dto.request.TextoRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoResponseDTO;
import org.springframework.web.multipart.MultipartFile;

public interface ITextoService {

    TextoPaginaDTO listarTextos(
            String filtro,
            Integer coda,
            Integer code,
            Integer codtipo,
            Integer estado,
            Integer pagina
    );

    TextoResponseDTO obtenerTexto(Integer codt);

    TextoResponseDTO adicionarTexto(TextoRequestDTO datos);
    
    TextoResponseDTO adicionarTexto(
            TextoRequestDTO datos,
            MultipartFile archivo
    );

    TextoResponseDTO modificarTexto(
            Integer codt,
            TextoRequestDTO datos
    );

    TextoResponseDTO modificarTexto(
            Integer codt,
            TextoRequestDTO datos,
            MultipartFile archivo
    );

    void eliminarTexto(Integer codt);

    void habilitarTexto(Integer codt);
}