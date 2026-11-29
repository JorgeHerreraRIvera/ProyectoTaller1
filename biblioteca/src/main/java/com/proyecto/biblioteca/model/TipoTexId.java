package com.proyecto.biblioteca.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class TipoTexId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "codt")
    private Integer codt;

    @Column(name = "codtipo")
    private Integer codtipo;

    public TipoTexId() {
    }

    public TipoTexId(Integer codt, Integer codtipo) {
        this.codt = codt;
        this.codtipo = codtipo;
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    public Integer getCodtipo() {
        return codtipo;
    }

    public void setCodtipo(Integer codtipo) {
        this.codtipo = codtipo;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TipoTexId)) {
            return false;
        }

        TipoTexId other = (TipoTexId) obj;

        return Objects.equals(codt, other.codt)
                && Objects.equals(codtipo, other.codtipo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codt, codtipo);
    }
}