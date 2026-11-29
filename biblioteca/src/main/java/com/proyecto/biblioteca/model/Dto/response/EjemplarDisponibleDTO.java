package com.proyecto.biblioteca.model.Dto.response;

public class EjemplarDisponibleDTO {

    private Integer codinv;
    private Integer codt;
    private String titulo;
    private Integer disponible;

    public EjemplarDisponibleDTO() {
    }

    public EjemplarDisponibleDTO(
            Integer codinv,
            Integer codt,
            String titulo,
            Integer disponible) {

        this.codinv = codinv;
        this.codt = codt;
        this.titulo = titulo;
        this.disponible = disponible;
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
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

    public Integer getDisponible() {
        return disponible;
    }

    public void setDisponible(Integer disponible) {
        this.disponible = disponible;
    }
}