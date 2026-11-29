package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.MenuE;

public interface MenuRepo extends JpaRepository<MenuE, Integer> {

    List<MenuE> findByEstado(Integer estado);
}