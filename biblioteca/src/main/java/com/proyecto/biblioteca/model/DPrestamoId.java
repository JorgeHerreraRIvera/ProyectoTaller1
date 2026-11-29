package com.proyecto.biblioteca.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class DPrestamoId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "codp")
    private Integer codp;

    @Column(name = "codinv")
    private Integer codinv;

    public DPrestamoId() {
    }

    public DPrestamoId(Integer codp, Integer codinv) {
        this.codp = codp;
        this.codinv = codinv;
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof DPrestamoId otro)) {
            return false;
        }

        return Objects.equals(codp, otro.codp)
                && Objects.equals(codinv, otro.codinv);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codp, codinv);
    }
}