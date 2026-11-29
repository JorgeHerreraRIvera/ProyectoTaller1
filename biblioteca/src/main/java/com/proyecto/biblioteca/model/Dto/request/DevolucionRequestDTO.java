package com.proyecto.biblioteca.model.Dto.request;

import java.util.List;

public class DevolucionRequestDTO {

    private Integer codp;
    private List<Integer> ejemplares;

    public DevolucionRequestDTO() {
    }

    public DevolucionRequestDTO(
            Integer codp,
            List<Integer> ejemplares) {

        this.codp = codp;
        this.ejemplares = ejemplares;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public List<Integer> getEjemplares() {
        return ejemplares;
    }

    public void setEjemplares(
            List<Integer> ejemplares) {

        this.ejemplares = ejemplares;
    }
}