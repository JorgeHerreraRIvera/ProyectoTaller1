package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "dprestamo")
public class DPrestamoE {

    @EmbeddedId
    private DPrestamoId id;

    @MapsId("codp")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codp", nullable = false)
    private MPrestamoE prestamo;

    @MapsId("codinv")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codinv", nullable = false)
    private EjemplarE ejemplar;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    public DPrestamoE() {
    }

    public DPrestamoId getId() {
        return id;
    }

    public void setId(DPrestamoId id) {
        this.id = id;
    }

    public MPrestamoE getPrestamo() {
        return prestamo;
    }

    public void setPrestamo(MPrestamoE prestamo) {
        this.prestamo = prestamo;
    }

    public EjemplarE getEjemplar() {
        return ejemplar;
    }

    public void setEjemplar(EjemplarE ejemplar) {
        this.ejemplar = ejemplar;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}