package com.proyecto.biblioteca.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "ddevol")
public class DDevolE {

    @EmbeddedId
    private DDevolId id;

    @MapsId("codd")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codd", nullable = false)
    private MDevolE devolucion;

    @MapsId("codinv")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codinv", nullable = false)
    private EjemplarE ejemplar;

    public DDevolE() {
    }

    public DDevolId getId() {
        return id;
    }

    public void setId(DDevolId id) {
        this.id = id;
    }

    public MDevolE getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(MDevolE devolucion) {
        this.devolucion = devolucion;
    }

    public EjemplarE getEjemplar() {
        return ejemplar;
    }

    public void setEjemplar(EjemplarE ejemplar) {
        this.ejemplar = ejemplar;
    }
}