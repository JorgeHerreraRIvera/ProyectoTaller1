
package com.proyecto.biblioteca.service;

import java.util.List;
import com.proyecto.biblioteca.model.AreaE;

public interface IAreaService {

    List<AreaE> listarAreas();

    AreaE buscarPorCodigo(Integer coda);

    AreaE adicionarArea(String nombre);

    AreaE modificarArea(Integer coda, String nombre);

    AreaE eliminarArea(Integer coda);

    AreaE habilitarArea(Integer coda);
}
