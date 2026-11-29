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
@Table(name = "tipotex")
public class TipoTexE {

    @EmbeddedId
    private TipoTexId id = new TipoTexId();

    @MapsId("codt")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codt", nullable = false)
    private TextoE texto;

    @MapsId("codtipo")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codtipo", nullable = false)
    private TipoE tipo;

    @Column(name = "docum", length = 200)
    private String docum;

    public TipoTexE() {
    }

    public TipoTexId getId() {
        return id;
    }

    public void setId(TipoTexId id) {
        this.id = id;
    }

    public TextoE getTexto() {
        return texto;
    }

    public void setTexto(TextoE texto) {
        this.texto = texto;
    }

    public TipoE getTipo() {
        return tipo;
    }

    public void setTipo(TipoE tipo) {
        this.tipo = tipo;
    }

    public String getDocum() {
        return docum;
    }

    public void setDocum(String docum) {
        this.docum = docum;
    }
}