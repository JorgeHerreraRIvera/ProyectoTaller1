package com.proyecto.biblioteca.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;

import com.proyecto.biblioteca.model.Dto.response.DigitalPaginaDTO;

public interface IDigitalService {

    // B-20: Buscar documentos digitales

    DigitalPaginaDTO buscarDigitales(
            String titulo,
            String autor,
            Integer coda,
            Integer code,
            Integer codtipo,
            Integer pagina
    );

    // B-20: Obtener opciones de filtros

    Map<String, List<Map<String, Object>>>
            obtenerCatalogos();

    // B-20.1: Obtener documento

    Resource obtenerDocumento(
            Integer codt,
            Integer codtipo
    ) throws IOException;
}