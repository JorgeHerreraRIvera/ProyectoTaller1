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
@Table(name = "mepro")
@IdClass(MeProId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeProE {

    @Id
    @Column(name = "codm")
    private Integer codm;

    @Id
    @Column(name = "codp")
    private Integer codp;
}