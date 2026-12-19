package com.proyecto.biblioteca.model.Dto.response;

import java.time.LocalDate;

public class DigitalResponseDTO {

    private Integer codt;
    private Integer codtipo;
    private String titulo;
    private String autores;
    private String area;
    private String editorial;
    private String tipo;
    private LocalDate fechapub;

    public DigitalResponseDTO(
            Integer codt,
            Integer codtipo,
            String titulo,
            String autores,
            String area,
            String editorial,
            String tipo,
            LocalDate fechapub) {

        this.codt = codt;
        this.codtipo = codtipo;
        this.titulo = titulo;
        this.autores = autores;
        this.area = area;
        this.editorial = editorial;
        this.tipo = tipo;
        this.fechapub = fechapub;
    }

    public Integer getCodt() {
        return codt;
    }

    public Integer getCodtipo() {
        return codtipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutores() {
        return autores;
    }

    public String getArea() {
        return area;
    }

    public String getEditorial() {
        return editorial;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getFechapub() {
        return fechapub;
    }
}