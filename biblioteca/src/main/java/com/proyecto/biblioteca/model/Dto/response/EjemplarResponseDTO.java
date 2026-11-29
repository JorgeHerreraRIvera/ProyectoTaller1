package com.proyecto.biblioteca.model.Dto.response;

public class EjemplarResponseDTO {

    private Integer codinv;

    private Integer disponible;

    private Integer estado;

    private Integer codt;

    private String titulo;

    private String perResp;

    private String perAnula;

    public EjemplarResponseDTO() {
    }

    public EjemplarResponseDTO(
            Integer codinv,
            Integer disponible,
            Integer estado,
            Integer codt,
            String titulo,
            String perResp,
            String perAnula) {

        this.codinv = codinv;
        this.disponible = disponible;
        this.estado = estado;
        this.codt = codt;
        this.titulo = titulo;
        this.perResp = perResp;
        this.perAnula = perAnula;
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
    }

    public Integer getDisponible() {
        return disponible;
    }

    public void setDisponible(Integer disponible) {
        this.disponible = disponible;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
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

    public String getPerResp() {
        return perResp;
    }

    public void setPerResp(String perResp) {
        this.perResp = perResp;
    }

    public String getPerAnula() {
        return perAnula;
    }

    public void setPerAnula(String perAnula) {
        this.perAnula = perAnula;
    }
}