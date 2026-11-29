
package com.proyecto.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.biblioteca.model.EditorialE;

@Repository
public interface EditorialRepo
        extends JpaRepository<EditorialE, Integer> {

}
