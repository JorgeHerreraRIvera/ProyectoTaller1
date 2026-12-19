
package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.AreaE;
import com.proyecto.biblioteca.repository.AreaRepo;
import com.proyecto.biblioteca.service.IAreaService;

@Service
public class AreaServiceImpl implements IAreaService {

    private final AreaRepo areaRepo;

    public AreaServiceImpl(AreaRepo areaRepo) {
        this.areaRepo = areaRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaE> listarAreas() {
        return areaRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public AreaE buscarPorCodigo(Integer coda) {
        return obtenerArea(coda);
    }

    @Override
    @Transactional
    public AreaE adicionarArea(String nombre) {

        AreaE area = new AreaE();
        area.setNombre(validarNombre(nombre));
        area.setEstado(1);

        return areaRepo.save(area);
    }

    @Override
    @Transactional
    public AreaE modificarArea(Integer coda, String nombre) {

        AreaE area = obtenerArea(coda);

        if (area.getEstado() != 1) {
            throw new IllegalStateException(
                "No se puede modificar un área dada de baja (mensajeDelBACK)"
            );
        }

        area.setNombre(validarNombre(nombre));

        return areaRepo.save(area);
    }

    @Override
    @Transactional
    public AreaE eliminarArea(Integer coda) {

        AreaE area = obtenerArea(coda);

        if (area.getEstado() == 0) {
            throw new IllegalStateException(
                "El área ya está dada de baja (mensajeDelBACK)"
            );
        }

        area.setEstado(0);

        return areaRepo.save(area);
    }

    @Override
    @Transactional
    public AreaE habilitarArea(Integer coda) {

        AreaE area = obtenerArea(coda);

        if (area.getEstado() == 1) {
            throw new IllegalStateException(
                "El área ya está habilitada (mensajeDelBACK)"
            );
        }

        area.setEstado(1);

        return areaRepo.save(area);
    }

    private AreaE obtenerArea(Integer coda) {

        return areaRepo.findById(coda)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "No existe el área con código: (mensajeDelBACK)" + coda
                )
            );
    }
    

	private String validarNombre(String nombre) {
	
	    if (nombre == null || nombre.trim().isEmpty()) {
	        throw new IllegalArgumentException(
	            "El nombre del área es obligatorio (mensajeDelBACK)"
	        );
	    }
	
	    String nombreLimpio = nombre.trim();
	
	    // ======>    PALABRA NO PERMITIDA
	
	    // =========>   VALIDACIÓN ORIGINAL
	    if (nombreLimpio.length() > 40) {
	        throw new IllegalArgumentException(
	            "El nombre del área no puede superar 40 caracteres (mensajeDelBACK)"
	        );
	    }
	    return nombreLimpio;
	}

    private boolean validaPalabra() {
    	return true;
    }
    
}
