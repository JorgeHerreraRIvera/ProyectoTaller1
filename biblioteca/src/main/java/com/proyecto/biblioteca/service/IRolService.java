
package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.RolE;
import com.proyecto.biblioteca.model.Dto.request.RolRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.RolPaginaDTO;

public interface IRolService {

    // METODO EXISTENTE

    List<RolE> obtenerRolesPorLogin(String login);

    // B-15: LISTAR ROLES

    RolPaginaDTO listarRoles(
            String filtro,
            Integer estado,
            Integer pagina);

    // B-15.1: ADICIONAR

    RolE adicionarRol(RolRequestDTO datos);

    // B-15.2: MODIFICAR

    RolE modificarRol(
            Integer codr,
            RolRequestDTO datos);

    // B-15.3: ELIMINAR LOGICAMENTE

    void eliminarRol(Integer codr);

    // B-15.4: HABILITAR

    void habilitarRol(Integer codr);
}
