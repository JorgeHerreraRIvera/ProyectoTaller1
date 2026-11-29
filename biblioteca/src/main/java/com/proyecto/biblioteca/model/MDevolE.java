package com.proyecto.biblioteca.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mdevol")
public class MDevolE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codd")
    private Integer codd;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "login", nullable = false)
    private UsuarioE responsable;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codp", nullable = false)
    private MPrestamoE prestamo;

    public MDevolE() {
    }

    public Integer getCodd() {
        return codd;
    }

    public void setCodd(Integer codd) {
        this.codd = codd;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public UsuarioE getResponsable() {
        return responsable;
    }

    public void setResponsable(UsuarioE responsable) {
        this.responsable = responsable;
    }

    public MPrestamoE getPrestamo() {
        return prestamo;
    }

    public void setPrestamo(MPrestamoE prestamo) {
        this.prestamo = prestamo;
    }
}