package com.proyecto.biblioteca.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class DDevolId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "codd")
    private Integer codd;

    @Column(name = "codinv")
    private Integer codinv;

    public DDevolId() {
    }

    public DDevolId(Integer codd, Integer codinv) {
        this.codd = codd;
        this.codinv = codinv;
    }

    public Integer getCodd() {
        return codd;
    }

    public void setCodd(Integer codd) {
        this.codd = codd;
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

        if (!(objeto instanceof DDevolId otro)) {
            return false;
        }

        return Objects.equals(codd, otro.codd)
                && Objects.equals(codinv, otro.codinv);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codd, codinv);
    }
}