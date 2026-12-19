package com.proyecto.biblioteca.model.Dto.response;

public class ProcesoAsignacionDTO {

    private Integer codp;
    private String nombre;
    private Boolean asignado;

    public ProcesoAsignacionDTO() {
    }

    public ProcesoAsignacionDTO(
            Integer codp,
            String nombre,
            Boolean asignado) {

        this.codp = codp;
        this.nombre = nombre;
        this.asignado = asignado;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getAsignado() {
        return asignado;
    }

    public void setAsignado(Boolean asignado) {
        this.asignado = asignado;
    }
}