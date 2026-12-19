package com.proyecto.biblioteca.model.Dto.request;

public class RolRequestDTO {

    private String nombre;

    public RolRequestDTO() {
    }

    public RolRequestDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}