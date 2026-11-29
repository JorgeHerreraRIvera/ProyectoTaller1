package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.EscribenE;
import com.proyecto.biblioteca.model.EscribenId;

public interface EscribenRepo
        extends JpaRepository<EscribenE, EscribenId> {

    List<EscribenE> findByTexto_Codt(Integer codt);

    void deleteByTexto_Codt(Integer codt);
}