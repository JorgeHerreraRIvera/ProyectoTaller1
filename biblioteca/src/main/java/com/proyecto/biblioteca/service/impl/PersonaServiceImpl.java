package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.request.PersonaCreateDTO;
import com.proyecto.biblioteca.model.DatoE;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.TelefonoE;
import com.proyecto.biblioteca.repository.DatoRepo;
import com.proyecto.biblioteca.repository.PersonaRepo;
import com.proyecto.biblioteca.repository.TelefonoRepo;
import com.proyecto.biblioteca.service.IPersonaService;
import com.proyecto.biblioteca.util.Constantes;

import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import com.proyecto.biblioteca.service.IFotoService;

import java.nio.file.Files;
import java.nio.file.Path;

import com.proyecto.biblioteca.dto.response.PersonaDetalleDTO;
import java.util.stream.Collectors;

import com.proyecto.biblioteca.dto.request.PersonaUpdateDTO;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class PersonaServiceImpl
        implements IPersonaService {

    private final PersonaRepo personaRepo;
    private final DatoRepo datoRepo;
    private final TelefonoRepo telefonoRepo;
    private final IFotoService fotoService;



	public PersonaServiceImpl(
	        PersonaRepo personaRepo,
	        DatoRepo datoRepo,
	        TelefonoRepo telefonoRepo,
	        IFotoService fotoService) {
	
	    this.personaRepo = personaRepo;
	    this.datoRepo = datoRepo;
	    this.telefonoRepo = telefonoRepo;
	    this.fotoService = fotoService;
	}

    @Override
    public List<PersonaE> obtenerPersonas() {

        return personaRepo.findAll();
    }

    // B-4.3 Eliminar lógicamente una persona
    @Override
    @Transactional
    public PersonaE eliminarPersona(Integer codper) {

        // Buscar la persona
        PersonaE persona = personaRepo.findById(codper)
            .orElseThrow(() -> new IllegalArgumentException(
                "Persona no encontrada."
            ));

        // Comprobar si ya está dada de baja
        if (Constantes.ESTADO_ANULADO.equals(persona.getEstado())) {
            throw new IllegalArgumentException(
                "La persona ya está dada de baja."
            );
        }

        // Eliminación lógica: conservar todos sus datos
        persona.setEstado(Constantes.ESTADO_ANULADO);

        return personaRepo.save(persona);
    }
    
    // B-4.4 Habilitar persona dada de baja
    @Override
    @Transactional
    public PersonaE habilitarPersona(Integer codper) {

        PersonaE persona = personaRepo.findById(codper)
            .orElseThrow(() -> new IllegalArgumentException(
                "Persona no encontrada."
            ));

        // Comprobar que la persona esté dada de baja
        if (Constantes.ESTADO_ACTIVO.equals(persona.getEstado())) {
            throw new IllegalArgumentException(
                "La persona ya se encuentra activa."
            );
        }

        // Habilitación lógica
        persona.setEstado(Constantes.ESTADO_ACTIVO);

        return personaRepo.save(persona);
    }

    @Override
    @Transactional
    public PersonaE guardarPersona(
            PersonaCreateDTO dto) {

        //---GUARDAR PERSONA----
        PersonaE persona = new PersonaE();

        persona.setNombre(dto.getNombre());
        persona.setAp(dto.getAp());
        persona.setAm(dto.getAm());
        persona.setGenero(dto.getGenero());

        //-----Toda persona nueva comienza activa.
        persona.setEstado(
            Constantes.ESTADO_ACTIVO
        );

        persona.setTipoper(dto.getTipoper());
        persona.setFoto(dto.getFoto());


        PersonaE personaGuardada =
                personaRepo.save(persona);


        Integer codper =
                personaGuardada.getCodper();

        // 2. GUARDAR CÉDULA SOLO SI FUE INGRESADA
        if (dto.getCi() != null) {

            // Impedir que una CI existente cambie de propietario
            if (datoRepo.existsById(dto.getCi())) {
                throw new IllegalArgumentException(
                    "La cédula ya pertenece a otra persona."
                );
            }

            DatoE dato = new DatoE();

            dato.setCi(dto.getCi());
            dato.setCodper(codper);

            datoRepo.save(dato);
        }

        // 3. GUARDAR TELÉFONOS

        if (dto.getTelefonos() != null) {

            for (String numero :
                    dto.getTelefonos()) {

                if (
                    numero != null
                    &&
                    !numero.trim().isEmpty()
                ) {

                    TelefonoE telefono =
                            new TelefonoE();

                    telefono.setCodper(codper);

                    telefono.setNumero(
                        numero.trim()
                    );

                    telefonoRepo.save(
                        telefono
                    );
                }
            }
        }


        /*Si todo salió correctamente,
          devolvemos la persona creada.*/

        return personaGuardada;
    }

	@Override
	@Transactional
	public PersonaE guardarPersonaConFoto(
	        PersonaCreateDTO dto,
	        MultipartFile foto) {
	
	    // Registrar normalmente si no hay fotografía
	    if (foto == null || foto.isEmpty()) {
	        return guardarPersona(dto);
	    }
	
	    // Validar fotografía antes de registrar
	    try {
	        fotoService.validarFoto(foto);
	    } catch (IOException error) {
	        throw new IllegalStateException(
	            "No se pudo validar la fotografía.",
	            error
	        );
	    }
	
	    // Registrar persona, cédula y teléfonos
	    PersonaE persona = guardarPersona(dto);
	
	    try {
	        // Guardar fotografía con nombre único
	        String rutaNueva = fotoService.guardarFoto(
	            foto,
	            persona.getCodper()
	        );
	
	        // Registrar limpieza si PostgreSQL falla
	        gestionarCambioFoto(rutaNueva, null);
	
	        // Guardar ruta en PERSONAS
	        persona.setFoto(rutaNueva);
	
	        return personaRepo.save(persona);
	
	    } catch (IOException error) {
	        throw new IllegalStateException(
	            "No se pudo guardar la fotografía.",
	            error
	        );
	    }
	}
	

    // B-3.2: Modificar fotografía de una persona
	@Override
	@Transactional
	public PersonaE modificarFoto(
	        Integer codper,
	        MultipartFile foto) {
	
	    // Buscar persona existente
	    PersonaE persona = personaRepo.findById(codper)
	        .orElseThrow(() -> new IllegalArgumentException(
	            "Persona no encontrada."
	        ));
	
	    // Conservar ruta de la fotografía anterior
	    String rutaAnterior = persona.getFoto();
	
	    // Validar fotografía nueva
	    try {
	        fotoService.validarFoto(foto);
	    } catch (IOException error) {
	        throw new IllegalStateException(
	            "No se pudo validar la fotografía.",
	            error
	        );
	    }
	
	    try {
	        // Guardar fotografía con nombre único
	        String rutaNueva = fotoService.guardarFoto(
	            foto,
	            codper
	        );
	
	        // Gestionar limpieza según la transacción
	        gestionarCambioFoto(rutaNueva, rutaAnterior);
	
	        // Actualizar ruta en PostgreSQL
	        persona.setFoto(rutaNueva);
	
	        return personaRepo.save(persona);
	
	    } catch (IOException error) {
	        throw new IllegalStateException(
	            "No se pudo modificar la fotografía.",
	            error
	        );
	    }
	}
    
	 // Consultar datos completos de una persona
	 @Override
	 @Transactional(readOnly = true)
	 public PersonaDetalleDTO obtenerDetallePersona(Integer codper) {
	
	     // Buscar la persona
	     PersonaE persona = personaRepo.findById(codper)
	         .orElseThrow(() -> new IllegalArgumentException(
	             "Persona no encontrada."
	         ));
	
	     // Consultar la cédula
	     Integer ci = datoRepo.findByCodper(codper)
	         .map(DatoE::getCi)
	         .orElse(null);
	
	     // Consultar los teléfonos
	     List<String> telefonos = telefonoRepo.findByCodper(codper)
	         .stream()
	         .map(TelefonoE::getNumero)
	         .collect(Collectors.toList());
	
	     // Preparar la respuesta
	     return new PersonaDetalleDTO(
	         persona.getCodper(),
	         ci,
	         persona.getNombre(),
	         persona.getAp(),
	         persona.getAm(),
	         persona.getGenero(),
	         persona.getTipoper(),
	         persona.getFoto(),
	         telefonos
	     );
	 }

	@Override
	@Transactional
	public PersonaE modificarPersona(
	        Integer codper,
	        PersonaUpdateDTO dto,
	        MultipartFile foto) {
	
	    // Buscar persona existente
	    PersonaE persona = personaRepo.findById(codper)
	        .orElseThrow(() -> new IllegalArgumentException(
	            "Persona no encontrada."
	        ));
	
	    // Validar nombre y campos obligatorios
	    if (dto.getNombre() == null ||
	            dto.getNombre().trim().isEmpty()) {
	        throw new IllegalArgumentException(
	            "El nombre es obligatorio."
	        );
	    }
	
	    if (dto.getGenero() == null ||
	            !Set.of("M", "F").contains(dto.getGenero())) {
	        throw new IllegalArgumentException(
	            "El género no es válido."
	        );
	    }
	
	    if (dto.getTipoper() == null ||
	            !Set.of("A", "P").contains(dto.getTipoper())) {
	        throw new IllegalArgumentException(
	            "El tipo de personal no es válido."
	        );
	    }
	
	    // Validar teléfonos antes de modificar registros
	    Set<String> telefonosValidos = new LinkedHashSet<>();
	
	    if (dto.getTelefonos() != null) {
	        for (String numero : dto.getTelefonos()) {
	
	            if (numero != null && !numero.trim().isEmpty()) {
	
	                String telefono = numero.trim();
	
	                if (telefono.length() > 20) {
	                    throw new IllegalArgumentException(
	                        "Un teléfono supera los 20 caracteres."
	                    );
	                }
	
	                telefonosValidos.add(telefono);
	            }
	        }
	    }
	
	    // Validar fotografía nueva
	    if (foto != null && !foto.isEmpty()) {
	        try {
	            fotoService.validarFoto(foto);
	        } catch (IOException error) {
	            throw new IllegalArgumentException(
	                "La fotografía no es válida.",
	                error
	            );
	        }
	    }
	
	    // Actualizar datos de PERSONAS
	    persona.setNombre(dto.getNombre().trim());
	    persona.setAp(dto.getAp() == null ? "" : dto.getAp().trim());
	    persona.setAm(dto.getAm() == null ? "" : dto.getAm().trim());
	    persona.setGenero(dto.getGenero());
	    persona.setTipoper(dto.getTipoper());
	
	    // Consultar cédula anterior
	    DatoE datoAnterior = datoRepo.findByCodper(codper)
	        .orElse(null);
	
	    Integer ciNueva = dto.getCi();
	    
	    // Evitar que una CI de otra persona sea reasignada
	    if (ciNueva != null) {

	        DatoE datoExistente = datoRepo.findById(ciNueva)
	            .orElse(null);

	        if (datoExistente != null &&
	                !datoExistente.getCodper().equals(codper)) {

	            throw new IllegalArgumentException(
	                "La cédula ya pertenece a otra persona."
	            );
	        }
	    }

	    // Reemplazar cédula solamente si cambió
	    if (datoAnterior != null &&
	            !datoAnterior.getCi().equals(ciNueva)) {
	
	        datoRepo.delete(datoAnterior);
	        datoRepo.flush();
	    }
	
	    if (ciNueva != null &&
	            (datoAnterior == null ||
	             !datoAnterior.getCi().equals(ciNueva))) {
	
	        DatoE datoNuevo = new DatoE();
	        datoNuevo.setCi(ciNueva);
	        datoNuevo.setCodper(codper);
	
	        datoRepo.save(datoNuevo);
	    }
	
	    // Reemplazar teléfonos de la persona
	    telefonoRepo.deleteByCodper(codper);
	    telefonoRepo.flush();
	
	    for (String numero : telefonosValidos) {
	
	        TelefonoE telefono = new TelefonoE();
	        telefono.setCodper(codper);
	        telefono.setNumero(numero);
	
	        telefonoRepo.save(telefono);
	    }
	
	    // Modificar fotografía solamente si se seleccionó otra
	    if (foto != null && !foto.isEmpty()) {

	        // Conservar ruta anterior
	        String rutaAnterior = persona.getFoto();

	        try {
	            // Guardar fotografía con nombre único
	            String rutaNueva = fotoService.guardarFoto(
	                foto,
	                codper
	            );

	            // Gestionar limpieza según la transacción
	            gestionarCambioFoto(rutaNueva, rutaAnterior);

	            // Actualizar ruta en PERSONAS
	            persona.setFoto(rutaNueva);

	        } catch (IOException error) {
	            throw new IllegalStateException(
	                "No se pudo actualizar la fotografía.",
	                error
	            );
	        }
	    }
	    return personaRepo.save(persona);
	}

	// Gestionar fotografías al finalizar la transacción
	private void gestionarCambioFoto(
	        String rutaNueva,
	        String rutaAnterior) {

	    TransactionSynchronizationManager.registerSynchronization(
	        new TransactionSynchronization() {

	            @Override
	            public void afterCompletion(int estado) {

	                if (estado == STATUS_COMMITTED) {

	                    // Eliminar la fotografía anterior
	                    if (rutaAnterior != null
	                            && !rutaAnterior.isBlank()
	                            && !rutaAnterior.equals(rutaNueva)) {

	                        try {
	                            fotoService.eliminarFoto(rutaAnterior);
	                        } catch (IOException error) {
	                            // Conservar registro del error
	                            System.err.println(
	                                "No se pudo eliminar la foto anterior: "
	                                + error.getMessage()
	                            );
	                        }
	                    }

	                } else {

	                    // Eliminar la fotografía nueva
	                    try {
	                        fotoService.eliminarFoto(rutaNueva);
	                    } catch (IOException error) {
	                        System.err.println(
	                            "No se pudo limpiar la foto nueva: "
	                            + error.getMessage()
	                        );
	                    }
	                }
	            }
	        }
	    );
	}
}