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
@Table(name = "rolme")
@IdClass(RolMeId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolMeE {

    @Id
    @Column(name = "codr")
    private Integer codr;

    @Id
    @Column(name = "codm")
    private Integer codm;
}