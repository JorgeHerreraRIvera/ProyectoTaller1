package com.proyecto.biblioteca.model.Dto.request;

public class MenuRequestDTO {

    private String nombre;

    public MenuRequestDTO() {
    }

    public MenuRequestDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}