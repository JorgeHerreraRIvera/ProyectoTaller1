package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.TipoTexE;
import com.proyecto.biblioteca.model.TipoTexId;

public interface TipoTexRepo
        extends JpaRepository<TipoTexE, TipoTexId> {

    List<TipoTexE> findByTexto_Codt(Integer codt);

    void deleteByTexto_Codt(Integer codt);
}