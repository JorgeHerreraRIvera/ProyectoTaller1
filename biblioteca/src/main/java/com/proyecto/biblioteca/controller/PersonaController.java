package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import com.proyecto.biblioteca.dto.request.PersonaCreateDTO;
import com.proyecto.biblioteca.dto.request.PersonaUpdateDTO;
import com.proyecto.biblioteca.dto.response.PersonaDetalleDTO;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.UsuarioE;
import com.proyecto.biblioteca.service.IPersonaService;

@RestController
@RequestMapping("/personas")
public class PersonaController {

    private final IPersonaService personaService;

    public PersonaController(IPersonaService personaService) {
        this.personaService = personaService;
    }

    // Consultar personas
    @GetMapping
    public List<PersonaE> obtenerPersonas() {

        return personaService.obtenerPersonas();
    }

    // Guardar persona sin archivo adjunto
    @PostMapping
    public PersonaE guardarPersona(
            @RequestBody PersonaCreateDTO dto) {

        return personaService.guardarPersona(dto);
    }

    // B-4.1 Registrar persona con fotografía opcional
    @PostMapping(
        value = "/con-foto",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, Object> guardarPersonaConFoto(
            @RequestPart("datos") String datos,
            @RequestParam(
                value = "foto",
                required = false
            ) MultipartFile foto) {

        PersonaCreateDTO dto;

        try {
            ObjectMapper mapper = new ObjectMapper();

            dto = mapper.readValue(
                datos,
                PersonaCreateDTO.class
            );

        } catch (JacksonException ex) {

            throw new IllegalArgumentException(
                "Los datos de la persona contienen un formato incorrecto."
            );
        }

        PersonaE persona =
            personaService.guardarPersonaConFoto(dto, foto);

        return Map.of(
            "persona", persona,
            "mensaje",
            "La persona fue registrada correctamente. (mensajeDelBACK)"
        );
    }

    // B-3.2 Modificar fotografía del usuario conectado
    @PostMapping(
        value = "/modificar-foto",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PersonaE modificarFoto(
            @AuthenticationPrincipal UsuarioE usuario,
            @RequestParam("foto") MultipartFile foto) {

        return personaService.modificarFoto(
            usuario.getCodper(),
            foto
        );
    }

    // Consultar datos completos de una persona
    @GetMapping("/{codper}/detalle")
    public PersonaDetalleDTO obtenerDetallePersona(
            @PathVariable Integer codper) {

        return personaService.obtenerDetallePersona(codper);
    }

    // B-4.2 Modificar datos de una persona
    @PutMapping(
        value = "/{codper}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, Object> modificarPersona(
            @PathVariable Integer codper,
            @RequestPart("datos") String datos,
            @RequestPart(
                value = "foto",
                required = false
            ) MultipartFile foto) {

        PersonaUpdateDTO dto;

        try {
            ObjectMapper mapper = new ObjectMapper();

            dto = mapper.readValue(
                datos,
                PersonaUpdateDTO.class
            );

        } catch (JacksonException ex) {

            throw new IllegalArgumentException(
                "Los datos de la persona contienen un formato incorrecto."
            );
        }

        PersonaE persona =
            personaService.modificarPersona(
                codper,
                dto,
                foto
            );

        return Map.of(
            "persona", persona,
            "mensaje",
            "Los datos de la persona se modificaron correctamente. (mensajeDelBACK)"
        );
    }

    // B-4.3 Eliminar lógicamente una persona
    @DeleteMapping("/{codper}")
    public Map<String, Object> eliminarPersona(
            @PathVariable Integer codper) {

        PersonaE persona =
            personaService.eliminarPersona(codper);

        return Map.of(
            "persona", persona,
            "mensaje",
            "La persona fue dada de baja correctamente. (mensajeDelBACK)"
        );
    }

    // B-4.4 Habilitar persona
    @PutMapping("/{codper}/habilitar")
    public Map<String, Object> habilitarPersona(
            @PathVariable Integer codper) {

        PersonaE persona =
            personaService.habilitarPersona(codper);

        return Map.of(
            "persona", persona,
            "mensaje",
            "La persona fue habilitada correctamente. (mensajeDelBACK)"
        );
    }
}