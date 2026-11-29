package com.proyecto.biblioteca.model.Dto.request;

public class EjemplarRequestDTO {

    private Integer codinv;

    private Integer codt;

    public EjemplarRequestDTO() {
    }

    public EjemplarRequestDTO(
            Integer codinv,
            Integer codt) {

        this.codinv = codinv;
        this.codt = codt;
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
}