package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.model.RolE;
import com.proyecto.biblioteca.model.RolUsuE;
import com.proyecto.biblioteca.repository.RolRepo;
import com.proyecto.biblioteca.repository.RolUsuRepo;
import com.proyecto.biblioteca.service.IRolService;

@Service
public class RolServiceImpl implements IRolService {

    private final RolUsuRepo rolUsuRepo;
    private final RolRepo rolRepo;

    public RolServiceImpl(
            RolUsuRepo rolUsuRepo,
            RolRepo rolRepo) {

        this.rolUsuRepo = rolUsuRepo;
        this.rolRepo = rolRepo;
    }

    @Override
    public List<RolE> obtenerRolesPorLogin(String login) {

        List<RolUsuE> relaciones =
                rolUsuRepo.findByLogin(login);

        List<RolE> roles = new ArrayList<>();

        for (RolUsuE relacion : relaciones) {

            rolRepo.findById(relacion.getCodr())
                    .ifPresent(roles::add);
        }

        return roles;
    }
}