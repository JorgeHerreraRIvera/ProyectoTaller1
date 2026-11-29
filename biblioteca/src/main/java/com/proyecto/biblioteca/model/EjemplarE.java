package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "ejemplares")
public class EjemplarE {

    @Id
    @Column(name = "codinv")
    private Integer codinv;

    @Column(name = "disponible", nullable = false)
    private Integer disponible = 1;

    @Column(name = "estado", nullable = false)
    private Integer estado = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codt", nullable = false)
    private TextoE texto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "per_resp", nullable = false)
    private UsuarioE responsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "per_anula")
    private UsuarioE anulador;

    public EjemplarE() {
    }

    public Integer getCodinv() {
        return codinv;
    }

    public void setCodinv(Integer codinv) {
        this.codinv = codinv;
    }

    public Integer getDisponible() {
        return disponible;
    }

    public void setDisponible(Integer disponible) {
        this.disponible = disponible;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public TextoE getTexto() {
        return texto;
    }

    public void setTexto(TextoE texto) {
        this.texto = texto;
    }

    public UsuarioE getResponsable() {
        return responsable;
    }

    public void setResponsable(UsuarioE responsable) {
        this.responsable = responsable;
    }

    public UsuarioE getAnulador() {
        return anulador;
    }

    public void setAnulador(UsuarioE anulador) {
        this.anulador = anulador;
    }
}