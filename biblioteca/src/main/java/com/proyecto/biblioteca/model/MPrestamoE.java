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
@Table(name = "mprestamo")
public class MPrestamoE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codp")
    private Integer codp;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "fini", nullable = false)
    private LocalDate fini;

    @Column(name = "ffin", nullable = false)
    private LocalDate ffin;

    @Column(name = "tipopres", nullable = false)
    private Integer tipopres;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ci", nullable = false)
    private DatoE estudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "login", nullable = false)
    private UsuarioE responsable;

    public MPrestamoE() {
    }

    public Integer getCodp() {
        return codp;
    }

    public void setCodp(Integer codp) {
        this.codp = codp;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalDate getFini() {
        return fini;
    }

    public void setFini(LocalDate fini) {
        this.fini = fini;
    }

    public LocalDate getFfin() {
        return ffin;
    }

    public void setFfin(LocalDate ffin) {
        this.ffin = ffin;
    }

    public Integer getTipopres() {
        return tipopres;
    }

    public void setTipopres(Integer tipopres) {
        this.tipopres = tipopres;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public DatoE getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(DatoE estudiante) {
        this.estudiante = estudiante;
    }

    public UsuarioE getResponsable() {
        return responsable;
    }

    public void setResponsable(UsuarioE responsable) {
        this.responsable = responsable;
    }
}