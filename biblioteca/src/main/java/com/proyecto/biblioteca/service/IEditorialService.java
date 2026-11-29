
package com.proyecto.biblioteca.service;

import java.util.List;
import com.proyecto.biblioteca.model.EditorialE;

public interface IEditorialService {

    List<EditorialE> listarEditoriales();

    EditorialE buscarPorCodigo(Integer code);

    EditorialE adicionarEditorial(String nombre);

    EditorialE modificarEditorial(
        Integer code,
        String nombre
    );

    EditorialE eliminarEditorial(Integer code);

    EditorialE habilitarEditorial(Integer code);
}
