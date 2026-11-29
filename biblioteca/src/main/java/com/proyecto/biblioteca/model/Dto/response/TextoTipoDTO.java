package com.proyecto.biblioteca.model.Dto.response;

public class TextoTipoDTO {

    private Integer codtipo;
    private String nombre;
    private Integer sw;
    private String docum;

    public TextoTipoDTO() {
    }

    public TextoTipoDTO(
            Integer codtipo,
            String nombre,
            Integer sw,
            String docum) {

        this.codtipo = codtipo;
        this.nombre = nombre;
        this.sw = sw;
        this.docum = docum;
    }

    public Integer getCodtipo() {
        return codtipo;
    }

    public void setCodtipo(Integer codtipo) {
        this.codtipo = codtipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getSw() {
        return sw;
    }

    public void setSw(Integer sw) {
        this.sw = sw;
    }

    public String getDocum() {
        return docum;
    }

    public void setDocum(String docum) {
        this.docum = docum;
    }
}
