package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "datos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DatoE {

    @Id
    @Column(name = "ci")
    private Integer ci;

    @Column(name = "codper", nullable = false, unique = true)
    private Integer codper;
}