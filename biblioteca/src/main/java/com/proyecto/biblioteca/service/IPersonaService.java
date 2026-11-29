
package com.proyecto.biblioteca.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.dto.request.PersonaCreateDTO;
import com.proyecto.biblioteca.model.PersonaE;

import com.proyecto.biblioteca.dto.response.PersonaDetalleDTO;

import com.proyecto.biblioteca.dto.request.PersonaUpdateDTO;

public interface IPersonaService {

    List<PersonaE> obtenerPersonas();

    // Conservamos el método JSON ya probado.
    PersonaE guardarPersona(PersonaCreateDTO dto);

    // Nuevo método para registrar con fotografía.
    PersonaE guardarPersonaConFoto(
        PersonaCreateDTO dto,
        MultipartFile foto
    );
    
    // B-3.2: Modificar fotografía del usuario conectado
    PersonaE modificarFoto(
        Integer codper,
        MultipartFile foto
    );
    
    // Consultar datos completos de una persona
    PersonaDetalleDTO obtenerDetallePersona(Integer codper);
    
	 // Modificar datos de una persona
	 PersonaE modificarPersona(
	     Integer codper,
	     PersonaUpdateDTO dto,
	     MultipartFile foto
	 );

	 // B-4.3 Eliminar lógicamente una persona
	 PersonaE eliminarPersona(Integer codper);
	 
	 // B-4.4 Habilitar persona dada de baja
	 PersonaE habilitarPersona(Integer codper);

}
