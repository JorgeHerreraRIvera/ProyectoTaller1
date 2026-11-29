package com.proyecto.biblioteca.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.PersonaE;

public interface PersonaRepo
        extends JpaRepository<PersonaE, Integer> {

    Optional<PersonaE> findByCodper(Integer codper);
}