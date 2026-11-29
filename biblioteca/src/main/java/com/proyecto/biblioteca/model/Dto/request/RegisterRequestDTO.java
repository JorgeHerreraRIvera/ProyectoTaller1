package com.proyecto.biblioteca.model.Dto.request;

import com.proyecto.biblioteca.model.RolE;

import jakarta.validation.constraints.NotBlank;
//import com.tuempresa.tuproyecto.entity.RolE;
//import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;

    @NotBlank(message = "El nombre completo es obligatorio.")
    private String nombreCompleto;

    private RolE rol; 
}
