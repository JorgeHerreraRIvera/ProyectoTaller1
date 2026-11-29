package com.proyecto.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "telefonos")
@IdClass(TelefonoId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TelefonoE {

    @Id
    @Column(name = "codper")
    private Integer codper;

    @Id
    @Column(
        name = "numero",
        length = 20
    )
    private String numero;
}