package com.proyecto.biblioteca.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "escriben")
public class EscribenE {

    @EmbeddedId
    private EscribenId id = new EscribenId();

    @MapsId("coda")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coda", nullable = false)
    private AutorE autor;

    @MapsId("codt")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codt", nullable = false)
    private TextoE texto;

    public EscribenE() {
    }

    public EscribenId getId() {
        return id;
    }

    public void setId(EscribenId id) {
        this.id = id;
    }

    public AutorE getAutor() {
        return autor;
    }

    public void setAutor(AutorE autor) {
        this.autor = autor;
    }

    public TextoE getTexto() {
        return texto;
    }

    public void setTexto(TextoE texto) {
        this.texto = texto;
    }
}