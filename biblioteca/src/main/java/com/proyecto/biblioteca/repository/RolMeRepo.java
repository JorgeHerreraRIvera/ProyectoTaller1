package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.RolMeE;
import com.proyecto.biblioteca.model.RolMeId;

public interface RolMeRepo
        extends JpaRepository<RolMeE, RolMeId> {

    List<RolMeE> findByCodr(Integer codr);
}