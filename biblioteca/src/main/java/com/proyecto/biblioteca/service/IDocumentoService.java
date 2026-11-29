package com.proyecto.biblioteca.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public interface IDocumentoService {

    // Guardar documento digital
    String guardarDocumento(
            MultipartFile archivo
    ) throws IOException;

    // Validar documento digital
    void validarDocumento(
            MultipartFile archivo
    );

    // Eliminar documento digital
    void eliminarDocumento(
            String nombreDocumento
    ) throws IOException;
}