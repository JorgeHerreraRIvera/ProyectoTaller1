package com.proyecto.biblioteca.model.Dto.response;

import java.util.List;

import com.proyecto.biblioteca.model.RolE;

public class RolPaginaDTO {

    private List<RolE> contenido;
    private Integer paginaActual;
    private Integer totalPaginas;
    private Long totalElementos;
    private Integer tamanioPagina;

    public RolPaginaDTO() {
    }

    public RolPaginaDTO(
            List<RolE> contenido,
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

    public List<RolE> getContenido() {
        return contenido;
    }

    public void setContenido(List<RolE> contenido) {
        this.contenido = contenido;
    }

    public Integer getPaginaActual() {
        return paginaActual;
    }

    public void setPaginaActual(Integer paginaActual) {
        this.paginaActual = paginaActual;
    }

    public Integer getTotalPaginas() {
        return totalPaginas;
    }

    public void setTotalPaginas(Integer totalPaginas) {
        this.totalPaginas = totalPaginas;
    }

    public Long getTotalElementos() {
        return totalElementos;
    }

    public void setTotalElementos(Long totalElementos) {
        this.totalElementos = totalElementos;
    }

    public Integer getTamanioPagina() {
        return tamanioPagina;
    }

    public void setTamanioPagina(Integer tamanioPagina) {
        this.tamanioPagina = tamanioPagina;
    }
}