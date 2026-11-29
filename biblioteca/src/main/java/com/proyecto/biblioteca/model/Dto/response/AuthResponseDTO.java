package com.proyecto.biblioteca.model.Dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponseDTO {

    private String login;

    private String message;

    private String jwt;

    private boolean status;

    private String fecha;

    private Integer cedula;

    private String user;

    private String username;

    private String foto;
}