
package com.proyecto.biblioteca.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public interface IFotoService {

    // Guardar fotografía
    String guardarFoto(
        MultipartFile archivo,
        Integer codper
    ) throws IOException;

    // Eliminar fotografía
    void eliminarFoto(
        String rutaFoto
    ) throws IOException;

    // Validar fotografía
    void validarFoto(
        MultipartFile archivo
    ) throws IOException;
}
