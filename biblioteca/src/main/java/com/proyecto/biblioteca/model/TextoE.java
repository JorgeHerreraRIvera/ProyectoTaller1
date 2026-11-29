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
@Table(name = "textos")
public class TextoE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codt")
    private Integer codt;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "resumen", length = 1000)
    private String resumen;

    @Column(name = "isbn", length = 20)
    private String isbn;

    @Column(name = "edicion")
    private Integer edicion;

    @Column(name = "fechapub")
    private LocalDate fechapub;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coda", nullable = false)
    private AreaE area;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code", nullable = false)
    private EditorialE editorial;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    public TextoE() {
    }

    public Integer getCodt() {
        return codt;
    }

    public void setCodt(Integer codt) {
        this.codt = codt;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getEdicion() {
        return edicion;
    }

    public void setEdicion(Integer edicion) {
        this.edicion = edicion;
    }

    public LocalDate getFechapub() {
        return fechapub;
    }

    public void setFechapub(LocalDate fechapub) {
        this.fechapub = fechapub;
    }

    public AreaE getArea() {
        return area;
    }

    public void setArea(AreaE area) {
        this.area = area;
    }

    public EditorialE getEditorial() {
        return editorial;
    }

    public void setEditorial(EditorialE editorial) {
        this.editorial = editorial;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}