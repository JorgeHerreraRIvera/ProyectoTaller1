package com.proyecto.biblioteca.model.Dto.response;

public class AsignacionItemDTO {

    private String codigo;
    private String nombre;
    private boolean asignado;

    public AsignacionItemDTO() {
    }

    public AsignacionItemDTO(
            String codigo,
            String nombre,
            boolean asignado) {

        this.codigo = codigo;
        this.nombre = nombre;
        this.asignado = asignado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isAsignado() {
        return asignado;
    }

    public void setAsignado(boolean asignado) {
        this.asignado = asignado;
    }
}