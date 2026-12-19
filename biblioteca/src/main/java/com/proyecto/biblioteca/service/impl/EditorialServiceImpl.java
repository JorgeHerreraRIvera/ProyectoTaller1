
package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.EditorialE;
import com.proyecto.biblioteca.repository.EditorialRepo;
import com.proyecto.biblioteca.service.IEditorialService;

@Service
public class EditorialServiceImpl implements IEditorialService {

    private final EditorialRepo editorialRepo;

    public EditorialServiceImpl(EditorialRepo editorialRepo) {
        this.editorialRepo = editorialRepo;
    }

    // =====================================
    // B-7: LISTAR EDITORIALES
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<EditorialE> listarEditoriales() {
        return editorialRepo.findAll();
    }

    // =====================================
    // B-7: BUSCAR POR CÓDIGO
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public EditorialE buscarPorCodigo(Integer code) {

        return editorialRepo.findById(code)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "No existe la editorial solicitada. (mensajeDelBACK)"
                    )
                );
    }

    // =====================================
    // B-7.1: ADICIONAR EDITORIAL
    // =====================================

	@Override
	@Transactional
	public EditorialE adicionarEditorial(String nombre) {
	
	    String nombreValidado = validarNombre(nombre);
	
	    EditorialE editorial = new EditorialE();
	
	    editorial.setNombre(nombreValidado);
	    editorial.setEstado(1);
	
	    return editorialRepo.save(editorial);
	}

    // =====================================
    // B-7.2: MODIFICAR EDITORIAL
    // =====================================


	@Override
	@Transactional
	public EditorialE modificarEditorial(
	        Integer code,
	        String nombre
	) {
	
	    EditorialE editorial = buscarPorCodigo(code);
	
	    if (editorial.getEstado() != 1) {
	        throw new IllegalStateException(
	            "No se puede modificar una editorial dada de baja. (mensajeDelBACK)"
	        );
	    }
	
	    String nombreValidado = validarNombre(nombre);
	
	    editorial.setNombre(nombreValidado);
	
	    return editorialRepo.save(editorial);
	}


    // =====================================
    // B-7: DAR DE BAJA
    // =====================================

    @Override
    @Transactional
    public EditorialE eliminarEditorial(Integer code) {

        EditorialE editorial = buscarPorCodigo(code);

        if (editorial.getEstado() == 0) {
            throw new IllegalStateException(
                "La editorial ya se encuentra dada de baja. (mensajeDelBACK)"
            );
        }

        editorial.setEstado(0);

        return editorialRepo.save(editorial);
    }

    // =====================================
    // B-7: HABILITAR
    // =====================================

    @Override
    @Transactional
    public EditorialE habilitarEditorial(Integer code) {

        EditorialE editorial = buscarPorCodigo(code);

        if (editorial.getEstado() == 1) {
            throw new IllegalStateException(
                "La editorial ya se encuentra habilitada. (mensajeDelBACK)"
            );
        }

        editorial.setEstado(1);

        return editorialRepo.save(editorial);
    }

    // =====================================
    // VALIDACIÓN DEL NOMBRE
    // =====================================

    private String validarNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Debe ingresar el nombre de la editorial. (mensajeDelBACK)"
            );
        }

        String nombreLimpio = nombre.trim();

        if (nombreLimpio.length() > 40) {
            throw new IllegalArgumentException(
                "El nombre de la editorial no puede superar 40 caracteres. (mensajeDelBACK)"
            );
        }

        return nombreLimpio;
    }
}
