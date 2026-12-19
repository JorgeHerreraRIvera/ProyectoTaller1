
package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.AutorE;
import com.proyecto.biblioteca.repository.AutorRepo;
import com.proyecto.biblioteca.service.IAutorService;

@Service
@Transactional
public class AutorServiceImpl implements IAutorService {

    private final AutorRepo autorRepo;

    public AutorServiceImpl(AutorRepo autorRepo) {
        this.autorRepo = autorRepo;
    }

    // =====================================
    // B-9: LISTAR AUTORES
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<AutorE> listarAutores() {
        return autorRepo.findAll();
    }

    // =====================================
    // BUSCAR POR CÓDIGO
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public AutorE buscarPorCodigo(Integer coda) {
        return obtenerAutor(coda);
    }

    // =====================================
    // B-9.1: ADICIONAR AUTOR
    // =====================================

    @Override
    public AutorE adicionarAutor(
        String nombre,
        String ap,
        String am,
        String genero
    ) {
    	validarApellidos(ap, am);
        AutorE autor = new AutorE();

        autor.setNombre(validarNombre(nombre));
        autor.setAp(validarApellido(ap));
        autor.setAm(validarApellido(am));
        autor.setGenero(validarGenero(genero));
        autor.setEstado(1);

        return autorRepo.save(autor);
    }

    // =====================================
    // B-9.2: MODIFICAR AUTOR
    // =====================================

    @Override
    public AutorE modificarAutor(
        Integer coda,
        String nombre,
        String ap,
        String am,
        String genero
    ) {

        AutorE autor = obtenerAutor(coda);

        if (autor.getEstado() != 1) {
            throw new IllegalStateException(
                "No se puede modificar un autor dado de baja. "
            );
        }
        validarApellidos(ap, am);

        autor.setNombre(validarNombre(nombre));
        autor.setAp(validarApellido(ap));
        autor.setAm(validarApellido(am));
        autor.setGenero(validarGenero(genero));

        return autorRepo.save(autor);
    }

    // =====================================
    // B-9.3: DAR DE BAJA LÓGICAMENTE
    // =====================================

    @Override
    public AutorE eliminarAutor(Integer coda) {

        AutorE autor = obtenerAutor(coda);

        if (autor.getEstado() != 1) {
            throw new IllegalStateException(
                "El autor ya se encuentra dado de baja. "
            );
        }

        autor.setEstado(0);

        return autorRepo.save(autor);
    }

    // =====================================
    // B-9.4: HABILITAR AUTOR
    // =====================================

    @Override
    public AutorE habilitarAutor(Integer coda) {

        AutorE autor = obtenerAutor(coda);

        if (autor.getEstado() != 0) {
            throw new IllegalStateException(
                "El autor ya se encuentra activo. "
            );
        }

        autor.setEstado(1);

        return autorRepo.save(autor);
    }

    // =====================================
    // MÉTODOS DE VALIDACIÓN
    // =====================================

    private AutorE obtenerAutor(Integer coda) {

        if (coda == null) {
            throw new IllegalArgumentException(
                "Debe indicar el código del autor. "
            );
        }

        return autorRepo.findById(coda)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "No existe el autor con código: " + coda
                )
            );
    }

    private String validarNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Debe ingresar el nombre del autor. "
            );
        }

        String valor = nombre.trim();

        if (valor.length() > 60) {
            throw new IllegalArgumentException(
                "El nombre no puede superar 60 caracteres. "
            );
        }

        return valor;
    }

    private String validarApellido(String apellido) {

        if (apellido == null || apellido.trim().isEmpty()) {
            return null;
        }

        String valor = apellido.trim();

        if (valor.length() > 40) {
            throw new IllegalArgumentException(
                "El apellido no puede superar 40 caracteres. "
            );
        }

        return valor;
    }


	private String validarGenero(String genero) {
	
	    if (genero == null || genero.trim().isEmpty()) {
	        throw new IllegalArgumentException(
	            "Debe seleccionar el género del autor. "
	        );
	    }
	
	    String valor = genero.trim().toUpperCase();
	
	    if (!valor.equals("M") && !valor.equals("F")) {
	        throw new IllegalArgumentException(
	            "El género debe ser M o F."
	        );
	    }
	
	    return valor;
	}


	private void validarApellidos(String ap, String am) {
	
	    boolean sinPaterno =
	        ap == null || ap.trim().isEmpty();
	
	    boolean sinMaterno =
	        am == null || am.trim().isEmpty();
	
	    if (sinPaterno && sinMaterno) {
	        throw new IllegalArgumentException(
	            "Debe ingresar al menos un apellido del autor. "
	        );
	    }
	}

}
