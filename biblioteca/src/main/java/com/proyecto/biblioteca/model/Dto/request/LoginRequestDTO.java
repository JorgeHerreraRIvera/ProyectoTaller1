package com.proyecto.biblioteca.model.Dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {

    @NotBlank(message = "El login es obligatorio.")
    private String login;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;
    
    /*  ANTERIOR CODIGO
    @NotBlank(message = "El nombre de usuario es obligatorio.")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria.")
    private String password;
    */
}