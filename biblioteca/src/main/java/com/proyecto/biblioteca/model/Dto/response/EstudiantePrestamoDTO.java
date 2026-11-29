package com.proyecto.biblioteca.model.Dto.response;

public class EstudiantePrestamoDTO {

    private Integer ci;
    private Integer codper;
    private String nombre;
    private String ap;
    private String am;
    private String nombreCompleto;

    public EstudiantePrestamoDTO() {
    }

    public EstudiantePrestamoDTO(
            Integer ci,
            Integer codper,
            String nombre,
            String ap,
            String am,
            String nombreCompleto) {

        this.ci = ci;
        this.codper = codper;
        this.nombre = nombre;
        this.ap = ap;
        this.am = am;
        this.nombreCompleto = nombreCompleto;
    }

    public Integer getCi() {
        return ci;
    }

    public void setCi(Integer ci) {
        this.ci = ci;
    }

    public Integer getCodper() {
        return codper;
    }

    public void setCodper(Integer codper) {
        this.codper = codper;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAp() {
        return ap;
    }

    public void setAp(String ap) {
        this.ap = ap;
    }

    public String getAm() {
        return am;
    }

    public void setAm(String am) {
        this.am = am;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(
            String nombreCompleto) {

        this.nombreCompleto = nombreCompleto;
    }
}