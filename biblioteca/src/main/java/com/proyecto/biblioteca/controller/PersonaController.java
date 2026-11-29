
package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import com.proyecto.biblioteca.dto.request.PersonaCreateDTO;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.service.IPersonaService;


import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.proyecto.biblioteca.model.UsuarioE;

import org.springframework.web.bind.annotation.PathVariable;
import com.proyecto.biblioteca.dto.response.PersonaDetalleDTO;

import org.springframework.web.bind.annotation.PutMapping;
import com.proyecto.biblioteca.dto.request.PersonaUpdateDTO;

import org.springframework.web.bind.annotation.DeleteMapping;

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

    // Guardar persona con fotografía
    @PostMapping(
        value = "/con-foto",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public PersonaE guardarPersonaConFoto(
            @RequestPart("datos") String datos,
            @RequestParam(
                value = "foto",
                required = false
            ) MultipartFile foto)
            throws JacksonException {

        ObjectMapper mapper = new ObjectMapper();

        PersonaCreateDTO dto = mapper.readValue(
            datos,
            PersonaCreateDTO.class
        );

        return personaService.guardarPersonaConFoto(
            dto,
            foto
        );
    }
    

    // B-3.2: Modificar foto del usuario conectado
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
	 public PersonaE modificarPersona(
	         @PathVariable Integer codper,
	         @RequestPart("datos") String datos,
	         @RequestPart(
	             value = "foto",
	             required = false
	         ) MultipartFile foto)
	         throws JacksonException {
	
	     // Convertir JSON a DTO
	     ObjectMapper mapper = new ObjectMapper();
	
	     PersonaUpdateDTO dto = mapper.readValue(
	         datos,
	         PersonaUpdateDTO.class
	     );
	
	     return personaService.modificarPersona(
	         codper,
	         dto,
	         foto
	     );
	 }

	  // B-4.3 Eliminar lógicamente una persona
	  @DeleteMapping("/{codper}")
	  public PersonaE eliminarPersona(
	    @PathVariable Integer codper) {

	    return personaService.eliminarPersona(codper);
	  }

	  // B-4.4 Habilitar persona dada de baja
	  @PutMapping("/{codper}/habilitar")
	  public PersonaE habilitarPersona(
	        @PathVariable Integer codper) {
	        return personaService.habilitarPersona(codper);
	  }
}
