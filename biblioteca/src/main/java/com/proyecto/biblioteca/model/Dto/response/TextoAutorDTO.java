package com.proyecto.biblioteca.model.Dto.response;

public class TextoAutorDTO {

    private Integer coda;
    private String nombre;
    private String ap;
    private String am;

    public TextoAutorDTO() {
    }

    public TextoAutorDTO(
            Integer coda,
            String nombre,
            String ap,
            String am) {

        this.coda = coda;
        this.nombre = nombre;
        this.ap = ap;
        this.am = am;
    }

    public Integer getCoda() {
        return coda;
    }

    public void setCoda(Integer coda) {
        this.coda = coda;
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
}
