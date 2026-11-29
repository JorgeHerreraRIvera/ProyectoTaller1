package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.ProcesoE;

public interface ProcesoRepo
        extends JpaRepository<ProcesoE, Integer> {

    List<ProcesoE> findByEstado(Integer estado);
}