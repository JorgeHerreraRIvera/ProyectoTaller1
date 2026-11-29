package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "procesos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codp")
    private Integer codp;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "enlace", nullable = false)
    private String enlace;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}