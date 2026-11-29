package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.RolE;

public interface RolRepo extends JpaRepository<RolE, Integer> {

    List<RolE> findByEstado(Integer estado);
}