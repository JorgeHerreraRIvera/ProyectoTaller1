
package com.proyecto.biblioteca.dto.request;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonaUpdateDTO {

    // Cédula opcional
    private Integer ci;

    // Datos personales
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private String tipoper;

    // Números telefónicos
    private List<String> telefonos;
}
