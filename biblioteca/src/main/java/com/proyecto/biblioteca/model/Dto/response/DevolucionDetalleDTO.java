package com.proyecto.biblioteca.model.Dto.response;

public class DevolucionDetalleDTO {

    private Integer codinv;
    private String titulo;

    public DevolucionDetalleDTO() {
    }

    public DevolucionDetalleDTO(
            Integer codinv,
            String titulo) {

        this.codinv = codinv;
        this.titulo = titulo;
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}