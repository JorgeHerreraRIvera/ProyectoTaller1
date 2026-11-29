package com.proyecto.biblioteca.dto.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonaCreateDTO {

    private Integer ci;

    private String nombre;

    private String ap;

    private String am;

    private String genero;

    private String tipoper;

    private String foto;

    private List<String> telefonos;
}