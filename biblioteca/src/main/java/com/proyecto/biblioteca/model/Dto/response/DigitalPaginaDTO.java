package com.proyecto.biblioteca.model.Dto.response;

import java.util.List;

public class DigitalPaginaDTO {

    private List<DigitalResponseDTO> contenido;
    private Integer paginaActual;
    private Integer totalPaginas;
    private Long totalElementos;
    private Integer tamanioPagina;

    public DigitalPaginaDTO(
            List<DigitalResponseDTO> contenido,
            Integer paginaActual,
            Integer totalPaginas,
            Long totalElementos,
            Integer tamanioPagina) {

        this.contenido = contenido;
        this.paginaActual = paginaActual;
        this.totalPaginas = totalPaginas;
        this.totalElementos = totalElementos;
        this.tamanioPagina = tamanioPagina;
    }

    public List<DigitalResponseDTO> getContenido() {
        return contenido;
    }

    public Integer getPaginaActual() {
        return paginaActual;
    }

    public Integer getTotalPaginas() {
        return totalPaginas;
    }

    public Long getTotalElementos() {
        return totalElementos;
    }

    public Integer getTamanioPagina() {
        return tamanioPagina;
    }
}