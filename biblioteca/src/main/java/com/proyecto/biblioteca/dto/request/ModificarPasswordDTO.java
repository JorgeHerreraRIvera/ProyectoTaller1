
package com.proyecto.biblioteca.dto.request;

public record ModificarPasswordDTO(
    Integer codper,
    String password,
    String repetirPassword
) {}
