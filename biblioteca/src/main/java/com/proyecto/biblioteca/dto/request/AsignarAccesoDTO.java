
package com.proyecto.biblioteca.dto.request;

public record AsignarAccesoDTO(
        Integer codper,
        String login,
        String password,
        String repetirPassword
) {
}
