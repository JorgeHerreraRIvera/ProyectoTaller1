
package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.TipoE;
import com.proyecto.biblioteca.repository.TipoRepo;
import com.proyecto.biblioteca.service.ITipoService;

@Service
public class TipoServiceImpl implements ITipoService {

    private final TipoRepo tipoRepo;

    public TipoServiceImpl(TipoRepo tipoRepo) {
        this.tipoRepo = tipoRepo;
    }

    // ======================================
    // LISTAR TIPOS
    // ======================================

    @Override
    @Transactional(readOnly = true)
    public List<TipoE> listarTipos() {

        return tipoRepo.findAll();
    }

    // ======================================
    // BUSCAR POR CÓDIGO
    // ======================================

    @Override
    @Transactional(readOnly = true)
    public TipoE buscarPorCodigo(Integer codtipo) {

        return obtenerTipo(codtipo);
    }

    // ======================================
    // ADICIONAR TIPO - B-8.1
    // ======================================

    @Override
    @Transactional
    public TipoE adicionarTipo(String nombre, Integer sw) {

        TipoE tipo = new TipoE();

        tipo.setNombre(validarNombre(nombre));
        tipo.setSw(validarSw(sw));
        tipo.setEstado(1);

        return tipoRepo.save(tipo);
    }

    // ======================================
    // MODIFICAR TIPO - B-8.2
    // ======================================

    @Override
    @Transactional
    public TipoE modificarTipo(
        Integer codtipo,
        String nombre,
        Integer sw
    ) {

        TipoE tipo = obtenerTipo(codtipo);

        if (tipo.getEstado() != 1) {
            throw new IllegalStateException(
                "No se puede modificar un tipo dado de baja. (mensajeDelBACK)"
            );
        }

        tipo.setNombre(validarNombre(nombre));
        tipo.setSw(validarSw(sw));

        return tipoRepo.save(tipo);
    }

    // ======================================
    // DAR DE BAJA - B-8
    // ======================================

    @Override
    @Transactional
    public TipoE eliminarTipo(Integer codtipo) {

        TipoE tipo = obtenerTipo(codtipo);

        if (tipo.getEstado() == 0) {
            throw new IllegalStateException(
                "El tipo ya se encuentra dado de baja. (mensajeDelBACK)"
            );
        }

        tipo.setEstado(0);

        return tipoRepo.save(tipo);
    }

    // ======================================
    // HABILITAR - B-8
    // ======================================

    @Override
    @Transactional
    public TipoE habilitarTipo(Integer codtipo) {

        TipoE tipo = obtenerTipo(codtipo);

        if (tipo.getEstado() == 1) {
            throw new IllegalStateException(
                "El tipo ya se encuentra habilitado. (mensajeDelBACK)"
            );
        }

        tipo.setEstado(1);

        return tipoRepo.save(tipo);
    }

    // ======================================
    // OBTENER REGISTRO
    // ======================================

    private TipoE obtenerTipo(Integer codtipo) {

        return tipoRepo.findById(codtipo)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "No existe un tipo con código:  (mensajeDelBACK)" + codtipo
                )
            );
    }

    // ======================================
    // VALIDAR NOMBRE
    // ======================================

    private String validarNombre(String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Debe ingresar el nombre del tipo. (mensajeDelBACK)"
            );
        }

        String nombreLimpio = nombre.trim();

        if (nombreLimpio.length() > 40) {
            throw new IllegalArgumentException(
                "El nombre no puede superar 40 caracteres. (mensajeDelBACK)"
            );
        }

        return nombreLimpio;
    }

    // ======================================
    // VALIDAR CON DOCUMENTO (SW)
    // ======================================

    private Integer validarSw(Integer sw) {

        if (sw == null || (sw != 0 && sw != 1)) {
            throw new IllegalArgumentException(
                "El campo Con Documento debe ser 0 o 1. (mensajeDelBACK)"
            );
        }

        return sw;
    }

}
