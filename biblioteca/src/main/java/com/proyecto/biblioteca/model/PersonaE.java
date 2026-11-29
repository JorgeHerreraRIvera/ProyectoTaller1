package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "personas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonaE {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "codper")
	private Integer codper;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "ap")
    private String ap;

    @Column(name = "am")
    private String am;

    @Column(name = "genero", nullable = false)
    private String genero;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "tipoper", nullable = false)
    private String tipoper;

    @Column(name = "foto")
    private String foto;
}