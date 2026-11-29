
package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.TipoE;

public interface ITipoService {

    List<TipoE> listarTipos();

    TipoE buscarPorCodigo(Integer codtipo);

    TipoE adicionarTipo(String nombre, Integer sw);

    TipoE modificarTipo(
        Integer codtipo,
        String nombre,
        Integer sw
    );

    TipoE eliminarTipo(Integer codtipo);

    TipoE habilitarTipo(Integer codtipo);

}
