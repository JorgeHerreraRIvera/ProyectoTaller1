package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.MeProE;
import com.proyecto.biblioteca.model.MeProId;

public interface MeProRepo
        extends JpaRepository<MeProE, MeProId> {

    List<MeProE> findByCodm(Integer codm);
}