package com.proyecto.biblioteca.model.Dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TextoResponseDTO {

    private Integer codt;
    private String titulo;
    private String resumen;
    private String isbn;
    private Integer edicion;
    private LocalDate fechapub;
    private Integer estado;

    private Integer coda;
    private String area;

    private Integer code;
    private String editorial;

    private List<TextoAutorDTO> autores = new ArrayList<>();
    private List<TextoTipoDTO> tipos = new ArrayList<>();

    public TextoResponseDTO() {
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getEdicion() {
        return edicion;
    }

    public void setEdicion(Integer edicion) {
        this.edicion = edicion;
    }

    public LocalDate getFechapub() {
        return fechapub;
    }

    public void setFechapub(LocalDate fechapub) {
        this.fechapub = fechapub;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public Integer getCoda() {
        return coda;
    }

    public void setCoda(Integer coda) {
        this.coda = coda;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public List<TextoAutorDTO> getAutores() {
        return autores;
    }

    public void setAutores(List<TextoAutorDTO> autores) {
        this.autores = autores;
    }

    public List<TextoTipoDTO> getTipos() {
        return tipos;
    }

    public void setTipos(List<TextoTipoDTO> tipos) {
        this.tipos = tipos;
    }
}
