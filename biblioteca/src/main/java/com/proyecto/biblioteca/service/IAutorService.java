
package com.proyecto.biblioteca.service;

import java.util.List;

import com.proyecto.biblioteca.model.AutorE;

public interface IAutorService {

    List<AutorE> listarAutores();

    AutorE buscarPorCodigo(Integer coda);

    AutorE adicionarAutor(
        String nombre,
        String ap,
        String am,
        String genero
    );

    AutorE modificarAutor(
        Integer coda,
        String nombre,
        String ap,
        String am,
        String genero
    );

    AutorE eliminarAutor(Integer coda);

    AutorE habilitarAutor(Integer coda);
}
