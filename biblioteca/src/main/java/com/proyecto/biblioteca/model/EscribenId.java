package com.proyecto.biblioteca.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EscribenId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "coda")
    private Integer coda;

    @Column(name = "codt")
    private Integer codt;

    public EscribenId() {
    }

    public EscribenId(Integer coda, Integer codt) {
        this.coda = coda;
        this.codt = codt;
    }

    public Integer getCoda() {
        return coda;
    }

    public void setCoda(Integer coda) {
        this.coda = coda;
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof EscribenId)) {
            return false;
        }

        EscribenId other = (EscribenId) obj;

        return Objects.equals(coda, other.coda)
                && Objects.equals(codt, other.codt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coda, codt);
    }
}