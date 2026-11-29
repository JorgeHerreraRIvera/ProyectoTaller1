
package com.proyecto.biblioteca.service;

import com.proyecto.biblioteca.model.UsuarioE;

public interface IUsuarioService {

    // B-4.5 Asignar datos de acceso
    UsuarioE asignarDatosAcceso(
            Integer codper,
            String login,
            String password
    );
    
    void modificarPassword(Integer codper, String nuevaPassword);

}
