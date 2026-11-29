
package com.proyecto.biblioteca.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PersonaDetalleDTO {

    private Integer codper;
    private Integer ci;

    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private String tipoper;
    private String foto;

    private List<String> telefonos;
}
