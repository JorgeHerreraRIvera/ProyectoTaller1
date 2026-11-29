package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.RolUsuE;
import com.proyecto.biblioteca.model.RolUsuId;

public interface RolUsuRepo
        extends JpaRepository<RolUsuE, RolUsuId> {

    List<RolUsuE> findByLogin(String login);
}