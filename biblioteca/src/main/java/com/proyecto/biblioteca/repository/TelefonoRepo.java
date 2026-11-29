package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.TelefonoE;
import com.proyecto.biblioteca.model.TelefonoId;

public interface TelefonoRepo
        extends JpaRepository<TelefonoE, TelefonoId> {

    List<TelefonoE> findByCodper(Integer codper);

    void deleteByCodper(Integer codper);
}