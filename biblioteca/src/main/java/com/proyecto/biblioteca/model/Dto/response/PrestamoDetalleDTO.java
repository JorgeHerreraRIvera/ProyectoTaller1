package com.proyecto.biblioteca.model.Dto.response;

public class PrestamoDetalleDTO {

    private Integer codinv;
    private String titulo;
    private Integer estado;

    public PrestamoDetalleDTO() {
    }

    public PrestamoDetalleDTO(
            Integer codinv,
            String titulo,
            Integer estado) {

        this.codinv = codinv;
        this.titulo = titulo;
        this.estado = estado;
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

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}